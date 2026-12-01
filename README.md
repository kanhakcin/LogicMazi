# LogicMaze — Um labirinto que ensina a pensar

Jogo Android **original**, inspirado nas mecânicas do [One Card Maze](https://onecardmaze.com/online-mazes), para ensinar alcançabilidade, condições, mudança de estado, planejamento e orientação. **Não reproduz** cartas, imagens nem trajetos do jogo original.

**Disciplina:** Programação de Dispositivos Móveis — UNIVALI · Prof. Thiago Felski Pereira, MSc.

## Recursos

- 12 labirintos autorais em `app/src/main/assets/mazes`, 4 por faixa (Iniciante, Intermediário, Avançado).
- Progressão em ordem: os níveis 5–8 abrem após concluir os 1–4, e os 9–12 após concluir os 1–8.
- Exploração com portas orientadas, giro em pontos ⟳ e mudança de face em pontos ⇄.
- Mensagem quando uma porta está bloqueada, rastro de nós com orientação/face, desfazer, reiniciar.
- Estado imutável no `GameViewModel` com `StateFlow` + `collectAsStateWithLifecycle`.
- Motor independente da interface em `model/GameRules.kt`; testes JUnit em `app/src/test`.
- Progresso local no Preferences DataStore, botão para apagar e nenhum login/permissão de internet.

## Como compilar

1. Instale Android Studio (JDK 17, Android SDK 35).
2. Abra a pasta **LogicMaze_Project** como projeto Gradle no Android Studio.
3. Aguarde a sincronização do Gradle. Se necessário, instale Gradle 8.9 ou use a distribuição configurada em `gradle/wrapper/gradle-wrapper.properties`.
4. Rode `:app:testDebugUnitTest` e depois `:app:assembleDebug` pela interface Gradle ou pelo terminal com Gradle 8.9.
5. Encontre o APK em `app/build/outputs/apk/debug/app-debug.apk` e instale em Android 7.0+.

**Aviso:** Este ZIP contém o **código-fonte**, não um APK pré-compilado. Para distribuição pública, crie um GitHub Release e anexe o APK gerado. O ambiente de geração não tinha Android SDK/Gradle para executar a compilação.

## Compatibilidade de dependências AndroidX

Este projeto utiliza `compileSdk = 35` e fixa `androidx.lifecycle` em `2.8.7`,
assim como `androidx.core:core` e `core-ktx` em `1.15.0`. A configuração
`resolutionStrategy.eachDependency` em `app/build.gradle.kts` impede que
versões transitivas `lifecycle 2.11.0` ou `core 1.19.1` selecionadas pelo Gradle
obriguem a compilar com Android API 37.

Se aparecer `:app:checkDebugAarMetadata`, faça **Sync Project with Gradle Files**
e depois **Build > Rebuild Project**. Para conferir o que foi resolvido, rode
`gradle :app:dependencies --configuration debugRuntimeClasspath` (se tiver
Gradle instalado) e procure por `androidx.lifecycle` e `androidx.core`.

**Limite da validação:** correção feita no código-fonte; ainda é necessário
executar Gradle no Android Studio para confirmar a compilação.

## Formato declarativo do labirinto (R5)

Um labirinto é um grafo. Nós (`nodes`) guardam coordenadas inteiras 2D, face, giro e destino de virada. Passagens (`passages`) têm uma direção e podem exigir `doorOrientation` (`UP`, `RIGHT`, `DOWN`, `LEFT`). `doorOrientation` é a orientação da **carta** em que a seta da porta aponta para cima. Girar muda a orientação lógica no estado e modifica que portas abrem. Cada virada muda para um nó da outra face e mantém a orientação. A saída pode exigir uma orientação final.

Exemplo completo e comentado (comentários são explicativos, não válidos em JSON):

```jsonc
{
  "id": 13, "title": "Exemplo", "tier": "Iniciante", "concept": "Condição",
  "start": "A", "initialOrientation": "UP", "requiredExitOrientation": null,
  "nodes": [
    {"id":"A","x":0,"y":0,"face":"FRONT","canRotate":true,"flipTo":null,"isExit":false},
    {"id":"B","x":1,"y":0,"face":"FRONT","canRotate":false,"flipTo":null,"isExit":true}
  ],
  "passages": [
    {"from":"A","to":"B","direction":"RIGHT","doorOrientation":"RIGHT","bidirectional":true}
  ]
}
```

Coloque arquivos `maze_01.json` a `maze_12.json` em `assets/mazes/`; a classe `MazeRepository` os lê. Para adicionar um 13º labirinto, estenda a faixa de IDs do repositório/menu; nenhuma alteração de tela é necessária. Para substituir um existente basta editar o JSON e recompilar.

### Símbolos e controles

- ●: jogador; círculo dourado: saída; rosa: ponto para virar; roxo: ponto para girar.
- Linha salmão e marca dourada: porta fechada; linha turquesa: passagem liberada.
- Setas de navegação: caminhar; ⟳: girar 90° em ponto permitido; ⇄: virar no ponto permitido.
- Rastro embaixo: nó(orientação,face). O jogo funciona sem tela de tutorial — cada mecânica é introduzida num labirinto curto.

## Estrutura

```text
app/src/main/java/com/logicmaze/educativo/
  MainActivity.kt             UI Compose/Canvas
  GameViewModel.kt            StateFlow e ações
  model/                      Grafo, estado, motor de regras puro
  data/                       JSON e DataStore
app/src/main/assets/mazes/   12 labirintos
app/src/test/                Testes JUnit
```

## Evidências e publicação (R8)

Antes da entrega, rodar e capturar screenshots reais do app: menu, nível 1, porta bloqueada, giro, virar face, rastro e nível concluído. Adicionar as imagens na pasta `captures/` e referenciá-las aqui. Este ZIP **não** contém imagens simulando testes. Crie um repositório público, registre commits reais ao longo do desenvolvimento, verifique o build após clone limpo e publique o APK em **Releases**. Inclua os dados finais de cada colaborador em `EQUIPE.md`.

## Declaração de uso de IA (R10)

O código-base, labirintos iniciais, testes e documentação foram gerados com auxílio de **ChatGPT (OpenAI)**. O responsável deve revisar as regras, a originalidade dos desenhos, executar os testes, corrigir possíveis problemas de compilação, validar os 12 labirintos em aparelho/emulador e explicar todas as decisões durante a apresentação. Nenhuma compilação Android ou teste em dispositivo foi afirmado como concluído aqui.

## Licença

Código-fonte sob MIT (arquivo `LICENSE`). Labirintos deste repositório criados para o projeto; autores podem optar por documentar licença CC BY 4.0 em arquivo específico para artes/dados após revisão.
