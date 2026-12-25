# CallNotes

Aplicativo Android nativo para importar gravações de chamadas já criadas pelo discador, transcrever com Groq e classificar demandas com OpenRouter.

## Requisitos

- Android Studio com JDK 17 e Android SDK 35.
- Android Gradle Plugin 8.7.3 e Gradle 8.9 ou superior.
- Um aparelho/discador que grave chamadas e permita selecionar a pasta pelo seletor de documentos do Android.
- Chaves próprias das APIs Groq e OpenRouter.

## Fluxo implementado

1. Selecione a pasta de gravações usando o SAF; a permissão de leitura é persistida.
2. Salve as chaves, endpoint/modelo OpenRouter e limite diário em Configurações.
3. O WorkManager varre a pasta a cada 15 minutos quando há rede. “Sincronizar agora” agenda uma varredura imediata.
4. Cada arquivo é comparado em tamanho e timestamp após 5 segundos; arquivos menores que 10 segundos não são enviados.
5. Os demais são transcritos pelo endpoint Groq e classificados pelo OpenRouter com JSON Schema.
6. Arquivos, transcrições, estados e demandas são mantidos no Room. Chaves são criptografadas com AES-GCM e uma chave do Android Keystore.

O limite local conta tentativas de requisição, não é um teto monetário garantido. O áudio e a transcrição são enviados aos provedores configurados. O número de telefone é opcional e pode ser corrigido na tela inicial.

## Compilação

Abra o projeto no Android Studio e gere o APK de depuração com `:app:assembleDebug`. O artefato é criado em `app/build/outputs/apk/debug/app-debug.apk`.
