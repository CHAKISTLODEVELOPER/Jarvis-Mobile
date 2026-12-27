# JARVIS Mobile

Assistente Android em desenvolvimento, com foco em uma experiência em português brasileiro.

## Estado atual
Esta primeira base entrega a estrutura Android, uma interface inicial em estilo azul neon e compilação automática de APK de depuração pelo GitHub Actions.

Ainda **não** estão integrados: palavra de ativação offline, reconhecimento de fala, voz Kokoro, execução em segundo plano ou provedor de IA online. Os controles visuais desta versão são demonstrativos e não devem ser confundidos com essas integrações.

## Compilar
Abra **Actions → Android CI → Run workflow** ou envie um commit. O workflow compila `app-debug.apk` e publica o APK como artefato por 7 dias.

## Requisitos
- Android 8.0 (API 26) ou superior
- Android Studio / Gradle 8.9
- JDK 17

## Próximas etapas
1. Implementar entrada de texto e camada de conversa.
2. Integrar reconhecimento offline e detecção da palavra “JARVIS”.
3. Integrar síntese Kokoro em pt-BR com modelo distribuído separadamente.
4. Adicionar provedor de IA online configurável, sem chave embutida no app.
5. Testar consumo de bateria, permissões e execução em segundo plano no dispositivo alvo.

Licença: MIT.
