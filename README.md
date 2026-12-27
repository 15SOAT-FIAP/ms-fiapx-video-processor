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

## Documentação adicional

As decisões de arquitetura valem para os dois microsserviços e ficam registradas no repositório do `ms-fiapx-video-api`:

- **[Architecture Decision Records (ADRs)](https://github.com/15SOAT-FIAP/ms-fiapx-video-api/blob/main/docs/adr/README.md)** - Registro das decisões arquiteturais do projeto, sua motivação e consequências
- **[Requests for Comments (RFCs)](https://github.com/15SOAT-FIAP/ms-fiapx-video-api/blob/main/docs/rfc/README.md)** - Propostas de mudança discutidas pelo time antes de virarem decisão
