package com.alangodoy.studioApp.business.escola.services.grade;

import com.alangodoy.studioApp.business.escola.converter.conteudo.DocumentoConverter;
import com.alangodoy.studioApp.business.escola.dto.out.conteudo.DocumentoResponseDTO;
import com.alangodoy.studioApp.infrastructure.exception.ResourceNotFoundException;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Documento;
import com.alangodoy.studioApp.infrastructure.infraEscola.entity.pedagogico.grade.Topico;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.DocumentoRepository;
import com.alangodoy.studioApp.infrastructure.infraEscola.repository.TopicoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.*;


import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentoService {

    private final DocumentoRepository documentoRepo;
    private final TopicoRepository topicoRepo;
    private final DocumentoConverter documentoConverter;


    @Value("${cloudflare.r2.account-id}")
    private String accountId;
    @Value("${cloudflare.r2.access-key-id}")
    private String accessKey;
    @Value("${cloudflare.r2.secret-key}")
    private String secretKey;
    @Value("${cloudflare.r2.bucket-name}")
    private String bucketName;
    @Value("${cloudflare.r2.endpoint}")
    private String endpoint;

    private S3Client createS3Client() {

        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);

        return S3Client.builder()
                .region(Region.of("auto"))
                .credentialsProvider(
                        StaticCredentialsProvider.create(credentials))
                .endpointOverride(URI.create(endpoint))
                .serviceConfiguration(S3Configuration.builder()
                        .checksumValidationEnabled(false)  // R2 não requer sempre
                        .build())
                .build();
    }


    /**
     * Salva arquivo no Railway volume + persiste Documento vinculado ao Tópico
     */
    public DocumentoResponseDTO salvar(Long topicoId, MultipartFile file) throws IOException {

        validarArquivo(file);

        Topico topico = topicoRepo.findById(topicoId)
                .orElseThrow(() -> new EntityNotFoundException("Tópico não encontrado: " + topicoId));


        String nomeUnico = gerarNomeUnico(file.getOriginalFilename());

        String path = "materiais/" + nomeUnico;
        S3Client s3Client = createS3Client();

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(path)
                .contentType(file.getContentType())
                .build();


        try (InputStream inputStream = file.getInputStream()) {
            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(inputStream, file.getSize()));
        }

        s3Client.close();

        Documento doc = Documento.builder()
                .nome(file.getOriginalFilename())
                .caminho(path)  // só nome do arquivo (path relativo)
                .tipo(detectarTipo(file.getContentType()))
                .tamanho(file.getSize())
                .topico(topico)  // ← VINCULA ao Tópico
                .build();

        Documento salvo = documentoRepo.save(doc);

        topico.getDocs().add(salvo);

        topicoRepo.save(topico);

        return documentoConverter.docsToResponseDTO(salvo);
    }

    /**
     * Carrega arquivo do volume Railway pelo ID do Documento
     */
    public byte[] carregar(Long documentoId) throws IOException {
        Documento doc = documentoRepo.findById(documentoId)
                .orElseThrow(() -> new EntityNotFoundException("Documento não encontrado"));

        S3Client s3Client = createS3Client();

        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(doc.getCaminho())
                .build();
        try {
            ResponseBytes<GetObjectResponse> responseBytes =
                    s3Client.getObject(
                            getObjectRequest,
                            ResponseTransformer.toBytes());

            byte[] bytes = responseBytes.asByteArray();

            s3Client.close();

            return bytes;
        } catch (NoSuchKeyException e) {
            s3Client.close();
            throw new IOException("Arquivo não existe em r2: " + doc.getCaminho(), e);
        } catch (S3Exception e) {
            s3Client.close();
            throw new IOException("Erro ao carregar arquivo  em r2: " + e.getMessage());
        }

    }

    @Transactional
    public void deletar(Long documentoId) {
        Documento doc = documentoRepo.findById(documentoId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Documento nao encontrado")
                );
        if (doc.getAtivo() == null) {
            doc.setAtivo(true);
        } else if (doc.getAtivo() != true) {
            throw new IllegalStateException("já Excluído");
        }
        log.info("caminho do arquivo: " + doc.getCaminho());
        String keyAtual = doc.getCaminho();
        String nomeArquivo = keyAtual.substring(keyAtual.lastIndexOf("/") + 1);
        String novaKey = "lixeira/" + nomeArquivo;
        log.info("caminho do arquivo:{},{},{} ", keyAtual, nomeArquivo, novaKey);
        S3Client s3Client = createS3Client();

        CopyObjectRequest copyReq = CopyObjectRequest.builder()
                .sourceBucket(bucketName).sourceKey(keyAtual)
                .destinationBucket(bucketName).destinationKey(novaKey)
                .build();
        log.info("copiando: ");
        s3Client.copyObject(copyReq);
        log.info("copiado: " + doc.getCaminho());
        DeleteObjectRequest deleteReq = DeleteObjectRequest.builder()
                .bucket(bucketName).key(keyAtual)
                .build();

        s3Client.deleteObject(deleteReq);
        log.info("deletado: " + doc.getCaminho());
        s3Client.close();

        doc.setAtivo(false);
        documentoRepo.save(doc);


    }

    // Helpers privados
    private void validarArquivo(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo vazio");
        }
        if (file.getSize() > 70 * 1024 * 1024) {  // 50MB
            throw new IllegalArgumentException("Arquivo muito grande (>50MB)");
        }
    }

    private String gerarNomeUnico(String original) {
        return UUID.randomUUID() + "_" + original;
    }

    private String detectarTipo(String contentType) {
        if (contentType == null) return "UNKNOWN";
        return contentType.contains("pdf") ? "PDF" :
                contentType.contains("word") || contentType.contains("docx") ? "DOCX" : "OTHER";
    }
}

