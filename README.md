# 📱 DocScanner - Digitalização Inteligente de Documentos

O **DocScanner** é um aplicativo Android nativo desenvolvido em **Kotlin** e **Jetpack Compose**, projetado para capturar, organizar, processar e extrair textos de documentos físicos com qualidade profissional.

---

## 🚀 Funcionalidades Principais

* **📷 Recorte Automático & Detecção de Bordas:** Integração com o *Google ML Kit Document Scanner* para reconhecer automaticamente os limites do papel, ajustar a perspectiva e remover superfícies indesejadas ao fundo.
* **📑 Escaneamento Multipáginas (PDF):** Captura de múltiplas páginas em sequência com compilação automática num único ficheiro PDF padronizado no formato A4.
* **📄 Filtro de Documento (Alto Contraste):** Remoção de sombras e limpeza de fundo para deixar as capturas com aspecto limpo de fotocópia.
* **📝 Reconhecimento de Texto por IA (OCR):** Leitura automática de caracteres em imagens e PDFs via *ML Kit Text Recognition*, permitindo a cópia direta do texto extraído para a área de transferência.
* **📁 Galeria Inteligente:** Exibição em grade com miniaturas reais da primeira página de imagens e ficheiros PDF (via `PdfRenderer`).
* **👁️ Visualização & 📤 Compartilhamento:** Integração nativa com leitores do sistema e envio direto via WhatsApp utilizando `FileProvider` e permissões temporárias de URI.
* **✏️ Gestão de Ficheiros:** Nomeação customizada dos documentos e confirmação de exclusão em modal.

---

## 🛠️ Tecnologias e Bibliotecas Utilizadas

* **Linguagem:** [Kotlin](https://kotlinlang.org/)
* **Interface do Usuário (UI):** [Jetpack Compose](https://developer.android.com/jetpack/compose) & Material 3
* **Câmera & Scanner:** [CameraX](https://developer.android.com/training/camerax) e [Google ML Kit Document Scanner](https://developers.google.com/ml-kit/vision/doc-scanner)
* **Processamento de Texto (OCR):** [Google ML Kit Text Recognition](https://developers.google.com/ml-kit/vision/text-recognition)
* **Carregamento de Imagens:** [Coil Compose](https://coil-kt.github.io/coil/compose/)
* **Renderização de PDF:** `android.graphics.pdf.PdfRenderer` e `PdfDocument`

---

## 📋 Pré-requisitos para Compilar o Projeto

* **Android Studio:** Jellyfish / Iguana ou superior
* **JDK:** 17 ou superior
* **Min SDK support:** 24 (Android 7.0)
* **Target SDK:** 34 ou superior

---

## 🔧 Como Executar o Projeto Localmente

1. Clone o repositório para o seu computador:
   ```bash
   git clone [https://github.com/nascimenthor/DocScanner1.git](https://github.com/nascimenthor/DocScanner1.git)
