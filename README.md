# PereiraPlugin 1.0.0

Plugin para servidor de testes — Purpur/Paper 1.21.4, Java 21, Maven.

> **Status de validação:** o código foi escrito, mas **NÃO foi compilado nem testado em servidor real**
> (o ambiente de criação não tinha Maven nem acesso à rede para baixar a Paper API).
> Foram feitas apenas verificações parciais (sintaxe Java, validade dos YAMLs e coerência
> entre plugin.yml, comandos e chaves de mensagem).

## Compilar
```
mvn clean package
```
JAR gerado em `target/PereiraPlugin-1.0.0.jar`. Requer JDK 21 e acesso a `https://repo.papermc.io`.

## Instalar e testar (Purpur 1.21.4)
1. Copie o JAR para `plugins/` e inicie o servidor (os arquivos são criados em `plugins/PereiraPlugin/`).
2. Pelo console, dê acesso a você uma única vez: `op SeuNick` **ou** `lp user SeuNick permission set pereiraplugin.admin true`.
3. Entre no jogo e teste, nesta ordem:
   - Boas-vindas: mensagem pessoal + mensagem global ao entrar.
   - Efeitos automáticos: Regeneração, Visão Noturna e Resistência (ícones/partículas) logo ao entrar.
   - `/limpa` remove os efeitos; `/efeitos` reaplica.
   - `/creativo`, `/gmc`, `/gms`, `/heal`, `/fly`, `/pinfo [jogador]`.
   - `/adm` (concede `pereiraplugin.admin` sem /op); `/adm remover` retira.
   - `/setworldspawn` (vanilla) → mensagem "Spawn do plugin salvo"; `/spawn` teleporta; reinicie e teste de novo.
   - CPS: use um auto-clicker/clique rápido (>20 CPS) e confirme o alerta, o intervalo anti-spam e que
     segurar o botão para quebrar bloco **não** gera alerta.

## Comandos e permissões
| Comando | Permissão | Padrão |
|---|---|---|
| /creativo | pereiraplugin.creativo | op |
| /adm [remover] | pereiraplugin.adm | op |
| /efeitos | pereiraplugin.efeitos | op |
| /limpa | pereiraplugin.limpa | op |
| /spawn | pereiraplugin.spawn | todos |
| /gms, /gmc | pereiraplugin.gamemode | op |
| /heal | pereiraplugin.heal | op |
| /fly | pereiraplugin.fly | op |
| /pinfo [jogador] | pereiraplugin.pinfo | op |
| (alertas de CPS, se restritos) | pereiraplugin.cps.alerta | op |
| (todas as anteriores) | pereiraplugin.admin | op |

## Arquivos
- `config.yml` — categorias: geral, mensagens, boas-vindas, cps, efeitos, spawn.
- `spawn.yml` — spawn salvo (mundo, x, y, z, yaw, pitch).
- `admins.yml` — UUIDs que receberam a permissão pelo /adm.

## Limitações conhecidas
- **/setworldspawn:** o spawn do plugin é salvo 1 tick após o comando, lendo o spawn do mundo. Se o comando
  vanilla falhar por um motivo que o plugin não consegue prever, pode ser salvo o spawn anterior do mundo.
- **CPS:** clique direito com a mão vazia (sem item) não envia pacote de uso ao servidor e não é contado.
  Segurar o botão direito (ex.: colocar blocos) repete ~5x/s por mecânica do cliente e conta como clique.
- Mudanças no `config.yml` exigem reiniciar o servidor (não há /reload do plugin).
