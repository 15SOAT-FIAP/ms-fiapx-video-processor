# ms-fiapx-video-processor

FIAP 15SOAT, Projeto FIAP X

Microsserviço responsável pelo **processamento dos vídeos** da FIAP X: consome o evento de upload concluído do S3, extrai os frames do vídeo, gera o `.zip` e publica o resultado na fila `video-status`.

---

## Estrutura do projeto

O código segue **Clean Architecture** com conceitos de **DDD**, na mesma organização em camadas do `ms-fiapx-video-api` ([ADR-0002](https://github.com/15SOAT-FIAP/ms-fiapx-video-api/blob/main/docs/adr/0002-adotar-clean-architecture-nos-microsservicos.md)).

```
br.com.fiapx.ms_fiapx_video_processor
├── domain/                       # Entidades, portas de saída e exceções de domínio
├── application/                  # Casos de uso
│   └── <caso-de-uso>/                # Interface do UseCase + Service com a implementação
├── adapters/                     # Conexão do domínio/aplicação com o mundo externo
│   ├── listeners/                    # Adaptadores de entrada: consumo da fila video-uploaded
│   └── gateways/                     # Adaptadores de saída: S3, fila video-status e extração de frames
├── config/                       # Configurações do Spring e dos clientes da AWS
└── shared/                       # Código compartilhado entre as camadas
```

O processor não expõe API REST, então não tem `controllers` nem `presenters`: a entrada são os `listeners`.

---

## Pré-requisitos

- JDK 25
- [ffmpeg](https://ffmpeg.org/download.html) no `PATH`, ou o caminho do binário em `FFMPEG_PATH`. Ele extrai os frames na aplicação e também roda nos testes de integração (`*IT`), que geram um vídeo sintético na hora
- Docker, para os testes de integração do S3, que sobem o LocalStack com Testcontainers

```bash
./mvnw verify   # testes unitários, testes de integração e gate de cobertura
```

---

## Variáveis de ambiente

| Variável                   | Descrição                                                         | Padrão      |
|----------------------------|-------------------------------------------------------------------|-------------|
| `S3_BUCKET`                | Bucket dos vídeos e dos resultados. **Obrigatória**               | -           |
| `AWS_REGION`               | Região da AWS                                                     | `us-east-1` |
| `AWS_ENDPOINT_URL`         | Endpoint alternativo da AWS, só para o LocalStack no ambiente local | -           |
| `FFMPEG_PATH`              | Caminho do binário do ffmpeg                                      | `ffmpeg`    |
| `FFMPEG_FRAMES_PER_SECOND` | Quantos frames são extraídos por segundo de vídeo                 | `1`         |
| `FFMPEG_TIMEOUT`           | Tempo máximo de extração de um vídeo                              | `10m`       |

As credenciais da AWS vêm da cadeia padrão do SDK: na AWS Academy, a `LabRole` do nó; no ambiente local, credenciais fictícias do LocalStack em `AWS_ACCESS_KEY_ID` e `AWS_SECRET_ACCESS_KEY`.

---

## Documentação adicional

As decisões de arquitetura valem para os dois microsserviços e ficam registradas no repositório do `ms-fiapx-video-api`:

- **[Architecture Decision Records (ADRs)](https://github.com/15SOAT-FIAP/ms-fiapx-video-api/blob/main/docs/adr/README.md)** - Registro das decisões arquiteturais do projeto, sua motivação e consequências
- **[Requests for Comments (RFCs)](https://github.com/15SOAT-FIAP/ms-fiapx-video-api/blob/main/docs/rfc/README.md)** - Propostas de mudança discutidas pelo time antes de virarem decisão
