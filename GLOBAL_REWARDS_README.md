# Global Rewards Feature - AxAFKZone

## 📋 Descrição

Sistema de recompensas globais que permite players com permissão específica receberem rewards em qualquer lugar do servidor, mesmo fora das zonas AFK configuradas.

## ✨ Características

- **Permissão Específica**: Apenas players com a permissão configurada recebem as recompensas globais
- **Intervalo Configurável**: Tempo entre recompensas totalmente configurável (padrão: 300 segundos / 5 minutos)
- **Actionbar Minimalista**: Exibe apenas uma actionbar simples no momento exato que o player recebe a recompensa (ex: "+1 Gema")
- **Pausa Automática em Zonas AFK**: Quando o player entra em uma zona AFK, o timer global pausa e só a recompensa da zona conta
- **Sistema de Pesos**: Usa o mesmo sistema de chances ponderadas das zonas normais
- **Compatível com Folia**: Usa `ScheduledExecutorService` para compatibilidade total com Folia

## 🔧 Configuração

A configuração foi adicionada ao arquivo `config.yml`:

```yaml
# global rewards - players with permission can receive rewards anywhere
global-rewards:
  # enable or disable global rewards feature
  enabled: true
  # permission required to receive global rewards
  permission: "axafkzone.globalreward"
  # interval in seconds between rewards (default: 300 = 5 minutes)
  interval-seconds: 300
  # number of rewards to give per interval
  roll-amount: 1
  # list of rewards (same structure as zone rewards)
  rewards:
    - chance: 100.0
      display: "+1 Gema"
      commands:
        - "give %player% diamond 1"
      items: []
```

## 🎮 Como Funciona

### 1. Timer Global
- Roda a cada 1 segundo verificando todos os players online
- Incrementa o contador apenas para players com a permissão configurada
- **Pausa automaticamente** se o player entrar em uma zona AFK

### 2. Detecção de Zonas
- O método `Zones.isPlayerInAnyZone(Player)` verifica se o player está em alguma zona AFK
- Se estiver em zona, o timer global **não incrementa**, mas mantém o progresso
- Ao sair da zona, o timer global **retoma** de onde parou

### 3. Distribuição de Recompensas
- Quando o timer atinge o intervalo configurado, as recompensas são sorteadas
- Usa o sistema de pesos (`chance`) igual ao das zonas normais
- Executa comandos e dá itens usando a classe `Reward` existente
- Exibe apenas uma actionbar com o texto configurado em `display`

### 4. Limpeza Automática
- Remove automaticamente players que desconectam
- **Não remove** ao trocar de mundo (mantém progresso)

## 🔑 Permissão

```
axafkzone.globalreward
```

Dê essa permissão aos players que devem receber recompensas globais.

## 📝 Exemplos de Configuração

### Exemplo 1: Recompensa de Moedas a cada 5 minutos
```yaml
global-rewards:
  enabled: true
  permission: "axafkzone.globalreward"
  interval-seconds: 300
  roll-amount: 1
  rewards:
    - chance: 100.0
      display: "<gradient:#FFD700:#FFA500>+100 Moedas</gradient>"
      commands:
        - "eco give %player% 100"
      items: []
```

### Exemplo 2: Múltiplas Recompensas com Chances Diferentes
```yaml
global-rewards:
  enabled: true
  permission: "axafkzone.vip.global"
  interval-seconds: 600
  roll-amount: 2
  rewards:
    - chance: 50.0
      display: "<gradient:#00FF00:#00AA00>+1 Esmeralda</gradient>"
      commands:
        - "give %player% emerald 1"
      items: []
    - chance: 30.0
      display: "<gradient:#FFD700:#FFA500>+50 Moedas</gradient>"
      commands:
        - "eco give %player% 50"
      items: []
    - chance: 20.0
      display: "<gradient:#FF0000:#AA0000>+1 Diamante</gradient>"
      commands:
        - "give %player% diamond 1"
      items: []
```

### Exemplo 3: Recompensa com Item Customizado
```yaml
global-rewards:
  enabled: true
  permission: "axafkzone.globalreward"
  interval-seconds: 180
  roll-amount: 1
  rewards:
    - chance: 100.0
      display: "+1 Caixa Misteriosa"
      commands: []
      items:
        - material: "CHEST"
          name: "<gradient:#FF00FF:#AA00FF>Caixa Misteriosa</gradient>"
          lore:
            - "<gray>Clique para abrir!"
          amount: 1
```

## 🔄 Reload

O sistema suporta reload completo via comando `/axafkzone reload`. Todas as configurações e recompensas serão recarregadas sem necessidade de reiniciar o servidor.

## 🏗️ Arquitetura Técnica

### Classes Modificadas

1. **config.yml** - Adicionada seção `global-rewards`
2. **Zones.java** - Adicionado método `isPlayerInAnyZone(Player)`
3. **Zone.java** - Adicionado getter `getZonePlayers()`
4. **AxAFKZone.java** - Integrado `GlobalRewardScheduler` no ciclo de vida do plugin
5. **Reload.java** - Adicionado suporte a reload do sistema global

### Nova Classe

**GlobalRewardScheduler.java** - Scheduler dedicado para recompensas globais
- Usa `ScheduledExecutorService` para compatibilidade com Folia
- Roda a cada 1 segundo (1000ms)
- Thread-safe com `ConcurrentHashMap`
- Sistema de pesos usando `RandomUtils.randomValue()`

## ⚠️ Observações Importantes

1. **Sem Mensagens de Progresso**: Diferente das zonas AFK normais, o sistema global **não exibe** title, subtitle, bossbar ou mensagens de contagem regressiva
2. **Prioridade de Zonas**: Quando um player está em uma zona AFK, apenas a recompensa da zona é contada
3. **Persistência de Timer**: O timer global é mantido quando o player troca de mundo, mas resetado ao desconectar
4. **Performance**: O scheduler roda a cada 1 segundo, muito menos intensivo que o ticker de zonas (50ms)

## 🧪 Testando

1. Dê a permissão `axafkzone.globalreward` a um player
2. Fique AFK em qualquer lugar do servidor (fora de zonas AFK)
3. Aguarde o intervalo configurado (padrão: 5 minutos)
4. Você verá apenas uma actionbar com a recompensa recebida
5. Entre em uma zona AFK e observe que o timer global para
6. Saia da zona e o timer global retoma

## 📊 Compatibilidade

- ✅ Bukkit/Spigot
- ✅ Paper
- ✅ **Folia** (usa ScheduledExecutorService ao invés de BukkitScheduler)
- ✅ Versões 1.16+

## 🐛 Debug

Para verificar se o sistema está funcionando:
1. Ative o console do servidor
2. Dê a permissão ao player
3. Use `/axafkzone reload` para garantir que as configurações foram carregadas
4. Verifique se não há erros no console
5. Use um intervalo curto (ex: 30 segundos) para testar rapidamente

---

**Desenvolvido seguindo os padrões do projeto AxAFKZone com abordagem minimalista e sem over-engineering.**
