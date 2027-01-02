# Galaxy Update Guard

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/galaxy-update-guard?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/galaxy-update-guard/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/galaxy-update-guard/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/galaxy-update-guard/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/galaxy-update-guard?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/galaxy-update-guard/releases/latest)

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [**Português (Brasil)**](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

O Galaxy Update Guard usa acesso root para pausar os serviços de atualização do sistema operacional no Samsung Galaxy e restaurar seus estados anteriores. As atualizações do sistema Google Play e de aplicativos não são afetadas.

Faz parte do [OneUI Mods](https://github.com/OneUI-Mods) e não é um aplicativo oficial da Samsung.

## Requisitos

- A instalação requer Android 17 (API 37) ou superior (`minSdk 37` / `targetSdk 37`).
- A pausa dos serviços de atualização funciona somente em dispositivos Samsung Galaxy executando Android 17 (API 37) com ambos os serviços de atualização da Samsung instalados como aplicativos de sistema.
- Utilize a conta de usuário principal do dispositivo. **Acesso root** é obrigatório para pausar e restaurar os serviços; Xposed e Vector não são necessários.

## Instalação e uso

1. Instale o APK de lançamento assinado pelo [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) ou [Releases](https://github.com/OneUI-Mods/galaxy-update-guard/releases).
2. Na aba **Atualizações do sistema**, ative **Bloquear atualizações do sistema** e conceda permissão no gerenciador de root. O app salva o estado atual de cada serviço antes de pausá-los.
3. Toque em **Atualizar status** e confirme que ambos os serviços exibem **Desativado**.
4. Para remover o bloqueio, desative **Bloquear atualizações do sistema**. Os estados salvos anteriormente serão restaurados, mantendo desativados os serviços que já estavam desativados por outro meio.

## Restauração e limitações

> **Restaure sempre o estado anterior dos serviços antes de desinstalar o aplicativo ou limpar seus dados.** O bloqueio permanece ativo mesmo se o acesso root temporário expirar; será necessário acesso root novamente para desfazê-lo.

- Se uma versão anterior tiver pausado apenas um serviço, toque em **Restaurar estado anterior** para restaurá-lo.
- Se aparecer “Restauração incompleta”, conceda acesso root e toque em **Restaurar estado anterior** na aba **Atualizações do sistema** para tentar novamente.
- Não é possível interromper uma atualização cuja instalação já foi iniciada.
- Não cobre variantes de operadoras que usam outros serviços de atualização, dispositivos gerenciados ou atualizações via USB ou modo de recuperação.

## Interface e configurações

O aplicativo usa Material 3 em toda a interface, dividida em duas abas:

- **Atualizações do sistema** — exibe o status e a versão de cada serviço, permite atualizar o status e seguir as orientações de restauração; erros recentes de operação são preservados mesmo após atualizações automáticas ao retornar à tela.
- **Informações** — oferece um seletor de idioma interno com **Padrão do sistema** e todos os 10 idiomas suportados.
  - Ative **Material You (Dynamic Color)** para adaptar as cores do tema ao papel de parede em dispositivos compatíveis; quando desativado ou indisponível, usa o tema azul padrão.
  - Abra **Licenças de código aberto** para pesquisar, ler e copiar o texto das licenças do app e de suas bibliotecas em tela cheia.

## Idiomas suportados

O aplicativo oferece suporte a todos os 10 idiomas abaixo:

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

Você pode alternar o idioma pelo **seletor de idioma dentro do aplicativo** na aba **Informações** (todos os 10 idiomas + Padrão do sistema) ou pelas configurações do Android 13+ em **Configurações → Aplicativos → Idiomas dos apps** (`android:localeConfig`).

## Privacidade e segurança

- Não acessa a internet nem envia telemetria. Não mantém serviços em segundo plano nem realiza verificações periódicas.
- Altera apenas o estado ativado/desativado dos dois serviços de atualização alvo, sem modificar o sistema, arquivos de atualização ou configurações de rede.

## Desenvolvimento, bugs e licença

Para manter o APK compacto, a compilação aplica redução de código com R8, remove recursos não utilizados e inclui apenas as traduções dos 10 idiomas suportados. O app usa Kotlin e AndroidX e não inclui bibliotecas nativas (`.so`).

- Para instruções de compilação e verificação, consulte o [guia do desenvolvedor (japonês)](development.md) e o [ambiente de compilação](build-environment.md).
- Relate problemas em [Issues](https://github.com/OneUI-Mods/galaxy-update-guard/issues) informando modelo do dispositivo, versões do sistema, do app e dos serviços de atualização, além dos passos para reproduzir.
- O aplicativo é distribuído sob a [Licença MIT](../LICENSE). As licenças e atribuições das bibliotecas estão disponíveis dentro do aplicativo.

## Apoie o desenvolvimento

Se este projeto é útil para você, considere apoiar meu trabalho pelo [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Apoie o desenvolvimento](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
