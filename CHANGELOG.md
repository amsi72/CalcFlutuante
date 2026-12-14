# Changelog — CalcFlutuante

Todas as alterações notáveis deste projeto são documentadas neste arquivo.

## [1.0.3] - 2026-12-14

### Adicionado
- Novo ícone adaptativo com identidade visual inspirada no tema **Saturno Órbita** (`ic_launcher_background.xml` e `ic_launcher_foreground.xml`).
- Separação de cores em três grupos funcionais no teclado: operadores básicos (`÷`, `×`, `-`, `+`), botão igual (`=`) e ações de limpeza/porcentagem (`C`, `%`, apagar).

### Alterado
- Alça de redimensionamento isolada no canto inferior direito fora da área clicável das teclas para evitar toques acidentais.
- Telas **Cores e Opacidade** e **Sobre** com botão de retorno na barra superior e itens de ação sem contorno de botão na tela **Sobre**.
- Descrição do aplicativo e notas de versão refinadas (`versionCode = 12`).

---

## [1.0.2] - 2026-12-14

### Adicionado
- Novo tema predefinido **Saturno Órbita** e atualização visual do aplicativo.

### Alterado
- Botão de fechar (`X`) na barra superior da janela flutuante estilizado em vermelho (`#E53935`).
- Incremento de versão para `1.0.2` (`versionCode = 11`).

---

## [1.0.1] - 2026-12-01

### Alterado
- Atualização direta sobre instalações existentes mantendo temas e preferências.
- Verificação e instalação interna de atualizações centralizada na tela **Sobre**.

---

## [1.0.0] - 2026-11-15

### Adicionado
- Lançamento inicial do **CalcFlutuante** em Kotlin e Jetpack Compose.
- Janela flutuante com arraste livre, minimização em bolha e redimensionamento pelas bordas e cantos.
- Visor com histórico contínuo, limpeza rápida e cópia do resultado ou expressão.
- Temas predefinidos, ajuste de opacidade e tela **Sobre**.
