# Padrões de Projeto - Justificativas

## Exercício 1: Sistema de Tarifas - STRATEGY

**Problema:** Calcular tarifas de transporte com regras diferentes para cada modalidade (terrestre usa distância, aéreo usa peso, marítimo usa volume).

**Por que Strategy?**
- Elimina `if/else` gigantes para decidir qual cálculo usar
- Cada modalidade fica em sua própria classe isolada
- Fácil adicionar novos tipos de transporte sem mexer no código existente
- Permite trocar o algoritmo de cálculo em tempo de execução
---

## Exercício 2: Plataforma de Pagamentos - FACTORY METHOD

**Problema:** Criar diferentes processadores de pagamento (cartão, boleto, PIX) sem que o código cliente conheça as classes concretas.

**Por que Factory Method?**
- Centraliza toda lógica de criação em um único lugar
- Cliente não precisa saber qual `new` usar
- Permite configuração dinâmica (tipo pode vir de arquivo, banco, etc)
- Fácil adicionar novos meios de pagamento
---

## Exercício 3: Sistema de Notícias - OBSERVER

**Problema:** Notificar múltiplos leitores automaticamente quando uma notícia é publicada em tópicos de interesse.

**Por que Observer?**
- Implementa comunicação 1-para-N (um tópico, vários leitores)
- Leitores podem se inscrever/desinscrever dinamicamente
- Baixo acoplamento: tópico não conhece classes concretas dos leitores
- Notificação automática: não precisa controlar manualmente quem avisar
---

## Exercício 4: Relatórios de Vendas - DECORATOR

**Problema:** Adicionar funcionalidades opcionais ao relatório (estatísticas, gráfico, PDF) de forma flexível e combinável.

**Por que Decorator?**
- Evita explosão de subclasses (com 3 funcionalidades = 8 classes diferentes)
- Permite combinar funcionalidades em qualquer ordem
- Cada decorator adiciona UMA responsabilidade (Single Responsibility)
- Não modifica o código do relatório original (Open/Closed)
---

## Exercício 5: Templates de Documentos - PROTOTYPE

**Problema:** Criar documentos rapidamente a partir de templates complexos que já têm estrutura, estilo e conteúdo padrão configurados.

**Por que Prototype?**
- Clonagem é mais rápida que criar objeto complexo do zero
- Templates já vêm configurados (cores, fontes, estrutura)
- Cada clone é independente do original (clone profundo)
- Evita passar muitos parâmetros no construtor
---