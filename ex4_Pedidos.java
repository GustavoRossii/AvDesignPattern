import java.util.*;

// ==================== PADRÃO DECORATOR ====================
// Classe simples de dados para representar um pedido
// É o "conteúdo" que vai aparecer nos relatórios
class Pedido {
    private int id;
    private String cliente;
    private double valor;
    
    public Pedido(int id, String cliente, double valor) {
        this.id = id;
        this.cliente = cliente;
        this.valor = valor;
    }
    
    public int getId() { return id; }
    public String getCliente() { return cliente; }
    public double getValor() { return valor; }
    
    // toString() formatado para exibição bonita
    @Override
    public String toString() {
        return String.format("Pedido #%-4d | Cliente: %-20s | R$ %,10.2f", 
                           id, cliente, valor);
    }
}

// Interface Component do padrão Decorator
// Define o contrato que TODOS os relatórios devem seguir
// (tanto o básico quanto os decorados)
interface Relatorio {
    void gerar();                    // Gera o relatório
    List<Pedido> getPedidos();       // Retorna os pedidos (necessário para decorators)
}

// Concrete Component: a implementação BASE do relatório
// É o relatório "pelado", sem nenhuma funcionalidade extra
class RelatorioBasico implements Relatorio {
    // Guarda os pedidos que serão exibidos
    protected List<Pedido> pedidos;
    
    public RelatorioBasico(List<Pedido> pedidos) {
        // Cria cópia da lista (boa prática: evita modificação externa)
        this.pedidos = new ArrayList<>(pedidos);
    }
    
    @Override
    public void gerar() {
        // Relatório básico: só lista os pedidos, nada mais
        System.out.println("\n" + "=".repeat(70));
        System.out.println(centrar("RELATÓRIO DE VENDAS - BÁSICO", 70));
        System.out.println("=".repeat(70));
        System.out.println("\nLISTA DE PEDIDOS:");
        System.out.println("-".repeat(70));
        
        // Loop simples para exibir cada pedido
        for (Pedido p : pedidos) {
            System.out.println("  " + p);
        }
        
        System.out.println("-".repeat(70));
        System.out.println("Total de pedidos: " + pedidos.size());
        System.out.println("=".repeat(70));
    }
    
    @Override
    public List<Pedido> getPedidos() {
        // Retorna cópia (não expõe lista interna)
        return new ArrayList<>(pedidos);
    }
    
    // Método auxiliar para centralizar texto
    protected static String centrar(String texto, int largura) {
        int espacos = (largura - texto.length()) / 2;
        return " ".repeat(espacos) + texto + " ".repeat(largura - espacos - texto.length());
    }
}

// Base Decorator: classe abstrata que TAMBÉM implementa Relatorio
// Ela "envolve" outro relatório e delega chamadas para ele
// É a base para todos os decorators concretos
abstract class RelatorioDecorator implements Relatorio {
    // IMPORTANTE: guarda referência para o relatório que está sendo decorado
    // Pode ser um RelatorioBasico OU outro decorator (aí fica empilhado!)
    protected Relatorio relatorioDecorado;
    
    public RelatorioDecorator(Relatorio relatorio) {
        this.relatorioDecorado = relatorio;
    }
    
    // Por padrão, apenas delega para o relatório decorado
    // Decorators concretos vão sobrescrever isso
    @Override
    public void gerar() {
        relatorioDecorado.gerar();
    }
    
    @Override
    public List<Pedido> getPedidos() {
        // Busca os pedidos do relatório decorado
        return relatorioDecorado.getPedidos();
    }
    
    protected static String centrar(String texto, int largura) {
        int espacos = (largura - texto.length()) / 2;
        return " ".repeat(espacos) + texto + " ".repeat(largura - espacos - texto.length());
    }
}

// Concrete Decorator 1: Adiciona ESTATÍSTICAS ao relatório
// Não modifica o relatório base, só adiciona informação extra no final
class DecoratorEstatisticas extends RelatorioDecorator {
    
    public DecoratorEstatisticas(Relatorio relatorio) {
        super(relatorio);
    }
    
    @Override
    public void gerar() {
        // PRIMEIRO: gera o relatório que está sendo decorado
        // Se for RelatorioBasico, mostra a lista de pedidos
        // Se for outro decorator, executa o que ele faz
        relatorioDecorado.gerar();
        
        // DEPOIS: adiciona a funcionalidade EXTRA (estatísticas)
        adicionarEstatisticas();
    }
    
    // Método privado que adiciona as estatísticas
    private void adicionarEstatisticas() {
        // Pega os pedidos do relatório decorado
        List<Pedido> pedidos = getPedidos();
        
        if (pedidos.isEmpty()) {
            System.out.println("\n ESTATÍSTICAS: Sem dados");
            return;
        }
        
        // Calcula estatísticas manualmente (sem streams para compatibilidade)
        double total = 0;
        double maior = Double.MIN_VALUE;  // Começa com menor valor possível
        double menor = Double.MAX_VALUE;  // Começa com maior valor possível
        
        for (Pedido p : pedidos) {
            double valor = p.getValor();
            total += valor;
            if (valor > maior) maior = valor;
            if (valor < menor) menor = valor;
        }
        
        double media = total / pedidos.size();
        
        // Exibe as estatísticas calculadas
        System.out.println("\n" + "=".repeat(70));
        System.out.println(centrar(" ESTATÍSTICAS DE FATURAMENTO", 70));
        System.out.println("=".repeat(70));
        System.out.printf("   Faturamento Total:     R$ %,15.2f\n", total);
        System.out.printf("   Ticket Médio:          R$ %,15.2f\n", media);
        System.out.printf("   Maior Venda:           R$ %,15.2f\n", maior);
        System.out.printf("   Menor Venda:           R$ %,15.2f\n", menor);
        System.out.printf("   Quantidade de Vendas:  %,15d\n", pedidos.size());
        System.out.println("=".repeat(70));
    }
}

// Concrete Decorator 2: Adiciona GRÁFICO ao relatório
// Desenha um gráfico de barras em ASCII
class DecoratorGrafico extends RelatorioDecorator {
    
    public DecoratorGrafico(Relatorio relatorio) {
        super(relatorio);
    }
    
    @Override
    public void gerar() {
        // Mesmo padrão: primeiro gera o que está decorando
        relatorioDecorado.gerar();
        // Depois adiciona o gráfico
        adicionarGrafico();
    }
    
    private void adicionarGrafico() {
        List<Pedido> pedidos = getPedidos();
        
        if (pedidos.isEmpty()) {
            System.out.println("\n GRÁFICO: Sem dados");
            return;
        }
        
        // Acha o valor máximo para normalizar o gráfico
        // (a maior barra vai ter 40 caracteres)
        double maxValor = 0;
        for (Pedido p : pedidos) {
            if (p.getValor() > maxValor) {
                maxValor = p.getValor();
            }
        }
        
        System.out.println("\n" + "=".repeat(70));
        System.out.println(centrar(" GRÁFICO DE VENDAS POR PEDIDO", 70));
        System.out.println("=".repeat(70));
        
        // Desenha uma barra para cada pedido
        for (Pedido p : pedidos) {
            // Calcula proporção: quanto maior o valor, mais barras
            int barras = (int) ((p.getValor() / maxValor) * 40);
            System.out.printf("  Pedido #%-4d: ", p.getId());
            // Desenha as barras (caractere █)
            for (int i = 0; i < barras; i++) {
                System.out.print("█");
            }
            System.out.printf(" R$ %,.2f\n", p.getValor());
        }
        
        System.out.println("=".repeat(70));
        System.out.printf("  Legenda: Cada █ +- R$ %.2f\n", maxValor / 40);
        System.out.println("=".repeat(70));
    }
}

// Concrete Decorator 3: Adiciona EXPORTAÇÃO PDF ao relatório
// Simula processo de exportação (na vida real chamaria biblioteca de PDF)
class DecoratorExportacaoPDF extends RelatorioDecorator {
    
    public DecoratorExportacaoPDF(Relatorio relatorio) {
        super(relatorio);
    }
    
    @Override
    public void gerar() {
        // Mesmo padrão: gera o decorado primeiro
        relatorioDecorado.gerar();
        // Depois "exporta" para PDF
        exportarPDF();
    }
    
    private void exportarPDF() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println(centrar(" EXPORTAÇÃO PARA PDF", 70));
        System.out.println("=".repeat(70));
        System.out.println("   Iniciando processo de exportação...");
        
        // Simula delay de processamento
        try { 
            Thread.sleep(300); 
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Simula etapas de geração de PDF
        System.out.println("   Gerando estrutura do documento PDF");
        System.out.println("   Formatando conteúdo");
        System.out.println("   Aplicando layout e estilos");
        System.out.println("   Incorporando gráficos e tabelas");
        
        // Gera nome único usando timestamp
        String arquivo = "relatorio_vendas_" + System.currentTimeMillis() + ".pdf";
        System.out.println("\n   Relatório exportado com sucesso!");
        System.out.println("   Arquivo: " + arquivo);
        System.out.println("   Local: C:\\Relatorios\\" + arquivo);
        System.out.println("=".repeat(70));
    }
}

// Classe principal para demonstrar o padrão Decorator
public class ex4_Pedidos {
    
    public static void main(String[] args) {
        // Cria lista de pedidos de exemplo
        List<Pedido> pedidos = Arrays.asList(
            new Pedido(1001, "João Silva", 1500.00),
            new Pedido(1002, "Maria Santos", 2300.00),
            new Pedido(1003, "Pedro Costa", 890.00),
            new Pedido(1004, "Ana Oliveira", 3200.00),
            new Pedido(1005, "Carlos Souza", 1750.00),
            new Pedido(1006, "Beatriz Lima", 4100.00),
            new Pedido(1007, "Rafael Alves", 620.00)
        );
        
        System.out.println("\n" + "█".repeat(70));
        System.out.println("█" + centrar("SISTEMA DE RELATÓRIOS DE VENDAS", 68) + "█");
        System.out.println("█".repeat(70));

        // === DEMO 1: Relatório Básico (sem decorators) ===
        System.out.println("\n" + "▓".repeat(70));
        System.out.println("▓" + centrar("DEMONSTRAÇÃO 1: RELATÓRIO BÁSICO", 68) + "▓");
        System.out.println("▓".repeat(70));
        
        // Só o básico: lista de pedidos, nada mais
        Relatorio relatorioBasico = new RelatorioBasico(pedidos);
        relatorioBasico.gerar();
        
        aguardar();

        // === DEMO 2: Básico + Estatísticas ===
        System.out.println("\n" + "▓".repeat(70));
        System.out.println("▓" + centrar("DEMONSTRAÇÃO 2: RELATÓRIO COM ESTATÍSTICAS", 68) + "▓");
        System.out.println("▓".repeat(70));
        
        // Agora "envolve" o básico com decorator de estatísticas
        // VEJA: DecoratorEstatisticas recebe RelatorioBasico no construtor
        Relatorio relatorioComEstatisticas = new DecoratorEstatisticas(
            new RelatorioBasico(pedidos)
        );
        // Quando chamar gerar(), vai mostrar: lista + estatísticas
        relatorioComEstatisticas.gerar();
        
        aguardar();

        // === DEMO 3: Básico + Estatísticas + Gráfico ===
        System.out.println("\n" + "▓".repeat(70));
        System.out.println("▓" + centrar("DEMONSTRAÇÃO 3: RELATÓRIO COM ESTATÍSTICAS + GRÁFICO", 68) + "▓");
        System.out.println("▓".repeat(70));
        
        // EMPILHAMENTO DE DECORATORS!
        // DecoratorGrafico envolve DecoratorEstatisticas que envolve RelatorioBasico
        // É tipo boneca russa: cada um adiciona algo
        Relatorio relatorioComGrafico = new DecoratorGrafico(
            new DecoratorEstatisticas(
                new RelatorioBasico(pedidos)
            )
        );
        // Quando chamar gerar(), vai mostrar: lista + estatísticas + gráfico
        relatorioComGrafico.gerar();
        
        aguardar();

        // === DEMO 4: TODOS os decorators juntos ===
        System.out.println("\n" + "▓".repeat(70));
        System.out.println("▓" + centrar("DEMONSTRAÇÃO 4: RELATÓRIO COMPLETO (TODAS FUNCIONALIDADES)", 68) + "▓");
        System.out.println("▓".repeat(70));
        
        // TRÊS CAMADAS DE DECORATORS!
        // PDF envolve Gráfico envolve Estatísticas envolve Básico
        // Resultado: lista + estatísticas + gráfico + exportação PDF
        Relatorio relatorioCompleto = new DecoratorExportacaoPDF(
            new DecoratorGrafico(
                new DecoratorEstatisticas(
                    new RelatorioBasico(pedidos)
                )
            )
        );
        relatorioCompleto.gerar();
    }
    
    // Método auxiliar para centralizar texto
    private static String centrar(String texto, int largura) {
        int espacos = (largura - texto.length()) / 2;
        return " ".repeat(espacos) + texto + " ".repeat(largura - espacos - texto.length());
    }
    
    // Método auxiliar para pausar e deixar usuário ler
    private static void aguardar() {
        System.out.println("\n[Pressione ENTER para continuar...]");
        try {
            System.in.read();
            while (System.in.available() > 0) System.in.read();
        } catch (Exception e) {
            // Ignora exceção
        }
    }
}

