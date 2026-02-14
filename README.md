# BedWars Plugin (Hypixel/MushMC style)

Plugin de BedWars para Spigot 1.12 com sistemas similares ao Hypixel e MushMC.

## Recursos

- **Arenas** – Múltiplas arenas configuráveis (lobby, spawns por time, camas)
- **Times** – Vermelho, Azul, Verde, Amarelo, Ciano, Branco, Rosa, Cinza
- **Camas** – Proteção por time; quem destruir a cama do inimigo elimina o time ao morrer
- **Geradores** – Ferro e Ouro na base de cada time (intervalos em `config.yml`)
- **Loja** – Clique em um **Villager** durante a partida para abrir a loja:
  - Blocos (lã, madeira, end stone, escada, vidro, obsidiana)
  - Armaduras (corrente, ferro, diamante)
  - Ferramentas (tesoura, picaretas, machados)
  - Armas (espadas, arco, flechas)
  - Utilidades (maçã dourada, fireball, TNT, ender pearl, água)
- **Scoreboard** – Jogadores, estado da partida, status das camas, kills
- **Respawn** – Se a cama estiver de pé, o jogador renasce no spawn do time; caso contrário, é eliminado

## Comandos

| Comando | Descrição | Permissão |
|--------|-----------|-----------|
| `/bw join <arena>` | Entrar em uma arena | - |
| `/bw leave` | Sair da partida | - |
| `/bw list` | Listar arenas e jogadores | - |
| `/bw start [arena]` | Iniciar a partida manualmente | `bedwars.admin` |
| `/bw create <nome>` | Criar nova arena | `bedwars.admin` |
| `/bw setlobby [arena]` | Definir lobby (onde está ou nome da arena) | `bedwars.admin` |
| `/bw setspawn <time> [arena]` | Definir spawn do time (RED, BLUE, etc.) | `bedwars.admin` |
| `/bw setbed <time> [arena]` | Definir cama (olhe para a cama) | `bedwars.admin` |

## Configuração de uma arena

1. Crie o mapa no mundo (ilhas, camas, construções).
2. ` /bw create <nome>` – cria a arena.
3. Fique no lobby e use `/bw setlobby <nome>`.
4. Para cada time (ex.: RED, BLUE):
   - Fique no spawn do time e use `/bw setspawn RED <nome>` (ou BLUE, GREEN, YELLOW, etc.).
   - Olhe para a cama do time e use `/bw setbed RED <nome>`.
5. Coloque **Villagers** no mapa para os jogadores abrirem a loja durante a partida.
6. Jogadores entram com `/bw join <nome>`.

## Arquivos

- `config.yml` – Tempos, mínimo/máximo de jogadores, intervalos dos geradores, preços da loja (referência).
- `messages.yml` – Mensagens (prefixo, arena, jogo, loja).
- `plugins/BedWars/arenas/<id>.yml` – Arenas criadas e salvas pelo plugin.

## Build

```bash
mvn clean package
```

O JAR estará em `target/BedWars-2.0.jar`. Coloque em `plugins/` do servidor Spigot 1.12.
