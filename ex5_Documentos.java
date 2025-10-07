import java.util.*;

// ==================== PADRÃO PROTOTYPE ====================
// Interface Prototype: define o contrato para objetos clonáveis
// Qualquer classe que implementar isso pode ser clonada
interface Prototype {
    Prototype clonar();
}

// Classe abstrata base para templates de documentos
// É abstrata porque cada tipo de documento (currículo, proposta, etc) 
// vai ter sua própria implementação
abstract class DocumentoTemplate implements Prototype {
    protected String tipoDocumento;  // Ex: "Currículo Profissional"
    protected String titulo;
    protected String conteudo;
    protected EstiloDocumento estilo;  // Composição: template TEM-UM estilo
    
    // Classe interna para encapsular o estilo do documento
    // Fica aqui dentro porque só faz sentido no contexto de DocumentoTemplate
    protected static class EstiloDocumento {
        String corPrimaria;
        String corSecundaria;
        String fonte;
        String tamanhoFonte;
        String logotipo;
        
        public EstiloDocumento(String corPrimaria, String corSecundaria, 
                              String fonte, String tamanhoFonte, String logotipo) {
            this.corPrimaria = corPrimaria;
            this.corSecundaria = corSecundaria;
            this.fonte = fonte;
            this.tamanhoFonte = tamanhoFonte;
            this.logotipo = logotipo;
        }
        
        // CONSTRUTOR DE CÓPIA: essencial para clone profundo!
        // Cria novo EstiloDocumento copiando valores do original
        // Se não tivesse isso, o clone teria referência para o MESMO estilo
        public EstiloDocumento(EstiloDocumento original) {
            this.corPrimaria = original.corPrimaria;
            this.corSecundaria = original.corSecundaria;
            this.fonte = original.fonte;
            this.tamanhoFonte = original.tamanhoFonte;
            this.logotipo = original.logotipo;
        }
    }
    
    public DocumentoTemplate(String tipoDocumento, String titulo) {
        this.tipoDocumento = tipoDocumento;
        this.titulo = titulo;
    }
    
    // Método para exibir o documento formatado bonitinho
    public void visualizar() {
        System.out.println("\n╔" + "═".repeat(68) + "╗");
        System.out.println("║ " + centrar(tipoDocumento.toUpperCase(), 66) + " ║");
        System.out.println("╠" + "═".repeat(68) + "╣");
        System.out.println("║  TÍTULO: " + ajustar(titulo, 55) + " ║");
        System.out.println("╠" + "─".repeat(68) + "╣");
        System.out.println("║  ESTILO:                                                      ║");
        System.out.println("║     Cor Primária: " + ajustar(estilo.corPrimaria, 45) + " ║");
        System.out.println("║     Cor Secundária: " + ajustar(estilo.corSecundaria, 43) + " ║");
        System.out.println("║     Fonte: " + ajustar(estilo.fonte + " (" + estilo.tamanhoFonte + ")", 52) + " ║");
        System.out.println("║     Logotipo: " + ajustar(estilo.logotipo, 49) + " ║");
        System.out.println("╠" + "─".repeat(68) + "╣");
        System.out.println("║  CONTEÚDO:                                                    ║");
        
        String[] linhas = conteudo.split("\n");
        for (String linha : linhas) {
            if (linha.length() > 64) {
                // Linha muito longa: corta e adiciona "..."
                System.out.println("║ " + linha.substring(0, 64) + "... ║");
            } else {
                System.out.println("║ " + ajustar(linha, 66) + " ║");
            }
        }
        
        System.out.println("╚" + "═".repeat(68) + "╝");
    }
    
    // Setters para personalização do documento clonado
    // Depois de clonar, o cliente chama esses métodos para customizar
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public void setConteudo(String conteudo) { this.conteudo = conteudo; }
    public void setCorPrimaria(String cor) { this.estilo.corPrimaria = cor; }
    public void setCorSecundaria(String cor) { this.estilo.corSecundaria = cor; }
    public void setFonte(String fonte, String tamanho) { 
        this.estilo.fonte = fonte;
        this.estilo.tamanhoFonte = tamanho;
    }
    public void setLogotipo(String logotipo) { this.estilo.logotipo = logotipo; }
    public String getTipoDocumento() { return tipoDocumento; }
    
    // Métodos auxiliares para formatação (pura apresentação)
    private String centrar(String texto, int largura) {
        int espacos = (largura - texto.length()) / 2;
        return " ".repeat(Math.max(0, espacos)) + texto + 
               " ".repeat(Math.max(0, largura - espacos - texto.length()));
    }
    
    private String ajustar(String texto, int largura) {
        if (texto.length() > largura) return texto.substring(0, largura - 3) + "...";
        return texto + " ".repeat(largura - texto.length());
    }
}

// Concrete Prototype 1: Template de Currículo
// Já vem com estrutura e estilos padrão configurados
class TemplateCurriculo extends DocumentoTemplate {
    
    public TemplateCurriculo() {
        super("Currículo Profissional", "Currículo - [Nome do Candidato]");

        this.estilo = new EstiloDocumento("#2C3E50", "#3498DB", "Arial", "11pt", 
                                         "[Logo Profissional]");
        // Cliente vai clonar isso e substituir os placeholders
        this.conteudo = 
            "═══════════════════════════════════════\n" +
            "DADOS PESSOAIS\n" +
            "Nome: [Nome Completo]\n" +
            "Email: [email@exemplo.com]\n" +
            "Telefone: [Telefone]\n\n" +
            "EXPERIÊNCIA PROFISSIONAL\n" +
            "[Cargo - Empresa (Período)]\n\n" +
            "FORMAÇÃO ACADÊMICA\n" +
            "[Graduação - Instituição]\n\n" +
            "HABILIDADES\n" +
            " [Habilidade 1]\n" +
            " [Habilidade 2]";
    }
    
    // MÉTODO DE CLONAGEM
    @Override
    public Prototype clonar() {
        // Cria nova instância (chama construtor)
        TemplateCurriculo clone = new TemplateCurriculo();
        // Copia os atributos do original para o clone
        clone.titulo = this.titulo;
        clone.conteudo = this.conteudo;
        // IMPORTANTE: usa construtor de cópia para clone profundo do estilo
        // Se fizesse clone.estilo = this.estilo, seria clone RASO (mesma referência)
        clone.estilo = new EstiloDocumento(this.estilo);
        return clone;
    }
}

// Concrete Prototype 2: Template de Proposta Comercial
class TemplatePropostaComercial extends DocumentoTemplate {
    
    public TemplatePropostaComercial() {
        super("Proposta Comercial", "Proposta - [Nome do Projeto]");
        
        this.estilo = new EstiloDocumento("#27AE60", "#F39C12", "Calibri", "12pt",
                                         "[Logo da Empresa]");
        
        // Estrutura padrão de proposta comercial
        this.conteudo = 
            "═══════════════════════════════════════\n" +
            "PROPOSTA COMERCIAL\n\n" +
            "Para: [Nome do Cliente]\n" +
            "Data: [Data]\n\n" +
            "1. APRESENTAÇÃO\n" +
            "[Apresentação da empresa]\n\n" +
            "2. ESCOPO DO PROJETO\n" +
            "[Descrição detalhada]\n\n" +
            "3. INVESTIMENTO\n" +
            "Valor: R$ [Valor]\n" +
            "Condições: [Condições]";
    }
    
    @Override
    public Prototype clonar() {
        // Mesmo padrão: cria novo + copia atributos + clone profundo do estilo
        TemplatePropostaComercial clone = new TemplatePropostaComercial();
        clone.titulo = this.titulo;
        clone.conteudo = this.conteudo;
        clone.estilo = new EstiloDocumento(this.estilo);
        return clone;
    }
}

// Concrete Prototype 3: Template de Relatório Executivo
class TemplateRelatorio extends DocumentoTemplate {
    
    public TemplateRelatorio() {
        super("Relatório Executivo", "Relatório - [Título]");
        this.estilo = new EstiloDocumento("#8E44AD", "#E74C3C", "Times New Roman", 
                                         "12pt", "[Logo Corporativo]");
        this.conteudo = 
            "═══════════════════════════════════════\n" +
            "RELATÓRIO EXECUTIVO\n\n" +
            "Período: [Período]\n" +
            "Elaborado por: [Nome]\n\n" +
            "1. SUMÁRIO EXECUTIVO\n" +
            "[Resumo dos principais pontos]\n\n" +
            "2. ANÁLISE DE DADOS\n" +
            "[Apresentação dos dados]\n\n" +
            "3. CONCLUSÕES\n" +
            "[Conclusões e recomendações]";
    }
    
    @Override
    public Prototype clonar() {
        TemplateRelatorio clone = new TemplateRelatorio();
        clone.titulo = this.titulo;
        clone.conteudo = this.conteudo;
        clone.estilo = new EstiloDocumento(this.estilo);
        return clone;
    }
}

// PROTOTYPE REGISTRY: gerencia os protótipos disponíveis
// É como um "catálogo" de templates que podem ser clonados
class GerenciadorTemplates {
    // Map guarda os protótipos: chave = tipo (string), valor = template
    private Map<String, DocumentoTemplate> catalogoTemplates;
    
    public GerenciadorTemplates() {
        this.catalogoTemplates = new HashMap<>();
        // Inicializa com os templates padrão
        inicializarCatalogo();
    }
    
    // Cria e guarda os protótipos no catálogo
    // Esses objetos vão servir de "molde" para clonagem
    private void inicializarCatalogo() {
        catalogoTemplates.put("curriculo", new TemplateCurriculo());
        catalogoTemplates.put("proposta", new TemplatePropostaComercial());
        catalogoTemplates.put("relatorio", new TemplateRelatorio());
    }
    
    // MÉTODO PRINCIPAL DO REGISTRY: cria documento clonando o protótipo
    // Cliente pede "quero um currículo" e recebe um CLONE do template
    public DocumentoTemplate criarDocumentoDoTemplate(String tipo) {
        // Busca o protótipo no catálogo
        DocumentoTemplate template = catalogoTemplates.get(tipo.toLowerCase());
        if (template == null) {
            throw new IllegalArgumentException("Template não encontrado: " + tipo);
        }
        // CLONA o protótipo e retorna (cada cliente recebe cópia independente)
        return (DocumentoTemplate) template.clonar();
    }
    
    // Método auxiliar para mostrar templates disponíveis
    public void listarTemplates() {
        System.out.println("\n╔" + "═".repeat(68) + "╗");
        System.out.println("║ " + centrar("CATÁLOGO DE TEMPLATES DISPONÍVEIS", 66) + " ║");
        System.out.println("╠" + "═".repeat(68) + "╣");
        
        int i = 1;
        for (Map.Entry<String, DocumentoTemplate> entry : catalogoTemplates.entrySet()) {
            System.out.println("║ " + i + ". " + ajustar(entry.getKey().toUpperCase() + 
                             " - " + entry.getValue().getTipoDocumento(), 63) + " ║");
            i++;
        }
        
        System.out.println("╚" + "═".repeat(68) + "╝");
    }
    
    // Métodos auxiliares de formatação
    private String centrar(String texto, int largura) {
        int espacos = (largura - texto.length()) / 2;
        return " ".repeat(Math.max(0, espacos)) + texto + 
               " ".repeat(Math.max(0, largura - espacos - texto.length()));
    }
    
    private String ajustar(String texto, int largura) {
        if (texto.length() > largura) return texto.substring(0, largura);
        return texto + " ".repeat(largura - texto.length());
    }
}

// Classe principal para demonstrar o padrão Prototype
public class ex5_Documentos {
    
    public static void main(String[] args) {
        System.out.println("\n" + "█".repeat(70));
        System.out.println("█" + centrar("SISTEMA DE TEMPLATES DE DOCUMENTOS", 68) + "█");
        System.out.println("█".repeat(70));
        
        // Cria o gerenciador (registry) que mantém os protótipos
        GerenciadorTemplates gerenciador = new GerenciadorTemplates();
        gerenciador.listarTemplates();
        
        // === DEMO 1: Currículos personalizados ===
        System.out.println("\n" + "▓".repeat(70));
        System.out.println("▓" + centrar("DEMONSTRAÇÃO 1: CURRÍCULOS PERSONALIZADOS", 68) + "▓");
        System.out.println("▓".repeat(70));
        
        // CLONA o template de currículo para João
        // Importante: cada clone é um objeto INDEPENDENTE
        DocumentoTemplate curriculoJoao = gerenciador.criarDocumentoDoTemplate("curriculo");
        // Personaliza para João (muda título, cor, logo, conteúdo)
        curriculoJoao.setTitulo("Currículo - João Silva");
        curriculoJoao.setCorPrimaria("#1ABC9C");
        curriculoJoao.setLogotipo("foto_joao.jpg");
        curriculoJoao.setConteudo(
            "═══════════════════════════════════════\n" +
            "DADOS PESSOAIS\n" +
            "Nome: João Silva\n" +
            "Email: joao.silva@email.com\n" +
            "Telefone: (11) 98765-4321\n\n" +
            "EXPERIÊNCIA PROFISSIONAL\n" +
            "Desenvolvedor Java Sênior - Tech Solutions (2020-Atual)\n" +
            " Desenvolvimento com Spring Boot\n" +
            " Liderança técnica de equipe\n\n" +
            "FORMAÇÃO\n" +
            "Ciência da Computação - USP (2019)\n\n" +
            "HABILIDADES\n" +
            " Java, Spring Boot\n" +
            " Padrões de Projeto"
        );
        
        System.out.println("\n Currículo de João criado:");
        curriculoJoao.visualizar();
        
        aguardar();
        
        // CLONA outro currículo para Maria
        // Vem do MESMO template, mas é objeto diferente do João
        DocumentoTemplate curriculoMaria = gerenciador.criarDocumentoDoTemplate("curriculo");
        curriculoMaria.setTitulo("Currículo - Maria Santos");
        curriculoMaria.setCorPrimaria("#E91E63");  // Cor diferente da João
        curriculoMaria.setFonte("Georgia", "11pt");
        curriculoMaria.setLogotipo("foto_maria.jpg");
        curriculoMaria.setConteudo(
            "═══════════════════════════════════════\n" +
            "DADOS PESSOAIS\n" +
            "Nome: Maria Santos\n" +
            "Email: maria.santos@email.com\n" +
            "Telefone: (11) 91234-5678\n\n" +
            "EXPERIÊNCIA\n" +
            "Gerente de Projetos - Consulting Group (2017-Atual)\n" +
            " Gestão com Scrum e Kanban\n" +
            " 15+ projetos entregues\n\n" +
            "FORMAÇÃO\n" +
            "MBA Gestão de Projetos - FGV (2020)\n\n" +
            "HABILIDADES\n" +
            " Scrum, Kanban, PMP\n" +
            " MS Project, Jira"
        );
    
        System.out.println("\n Currículo de Maria criado:");
        curriculoMaria.visualizar();
        
        aguardar();
        
        // === DEMO 2: Proposta Comercial ===
        System.out.println("\n" + "▓".repeat(70));
        System.out.println("▓" + centrar("DEMONSTRAÇÃO 2: PROPOSTA COMERCIAL", 68) + "▓");
        System.out.println("▓".repeat(70));
        
        // Clona template de proposta
        DocumentoTemplate proposta = gerenciador.criarDocumentoDoTemplate("proposta");
        proposta.setTitulo("Proposta - Desenvolvimento Sistema Web");
        proposta.setLogotipo("logo_techsolutions.png");
        proposta.setConteudo(
            "═══════════════════════════════════════\n" +
            "PROPOSTA COMERCIAL\n\n" +
            "Para: Empresa ABC Ltda\n" +
            "Data: 04/10/2025\n\n" +
            "1. APRESENTAÇÃO\n" +
            "TechSolutions - Soluções web corporativas\n\n" +
            "2. ESCOPO\n" +
            " Sistema de gestão completo\n" +
            " Interface responsiva\n" +
            " Dashboard com relatórios\n\n" +
            "3. INVESTIMENTO\n" +
            "Valor: R$ 120.000,00\n" +
            "Condições: 40% entrada + 6x parcelas"
        );
        
        System.out.println("\n Proposta criada:");
        proposta.visualizar();
        
        aguardar();
        
        // === DEMO 3: Relatório Executivo ===
        System.out.println("\n" + "▓".repeat(70));
        System.out.println("▓" + centrar("DEMONSTRAÇÃO 3: RELATÓRIO EXECUTIVO", 68) + "▓");
        System.out.println("▓".repeat(70));
        
        DocumentoTemplate relatorio = gerenciador.criarDocumentoDoTemplate("relatorio");
        relatorio.setTitulo("Relatório Mensal - Setembro 2025");
        relatorio.setCorPrimaria("#FF5722");
        relatorio.setConteudo(
            "═══════════════════════════════════════\n" +
            "RELATÓRIO EXECUTIVO\n\n" +
            "Período: Setembro/2025\n" +
            "Elaborado por: Diretoria Comercial\n\n" +
            "1. SUMÁRIO\n" +
            "Crescimento de 18% nas vendas\n" +
            "Meta mensal superada em 12%\n\n" +
            "2. ANÁLISE\n" +
            " Total vendas: R$ 2.850.000,00\n" +
            " Novos clientes: 45\n" +
            " Taxa de conversão: 28%\n\n" +
            "3. CONCLUSÕES\n" +
            "Excelente performance comercial"
        );
        
        System.out.println("\n Relatório criado:");
        relatorio.visualizar();
        
        aguardar();
        
        // === DEMO 4: Prova que os clones são independentes ===
        System.out.println("\n" + "▓".repeat(70));
        System.out.println("▓" + centrar("DEMONSTRAÇÃO 4: INDEPENDÊNCIA ENTRE CLONES", 68) + "▓");
        System.out.println("▓".repeat(70));
        
        System.out.println("\n Criando dois currículos do mesmo template...");
        // Clona dois currículos do MESMO protótipo
        DocumentoTemplate curriculo1 = gerenciador.criarDocumentoDoTemplate("curriculo");
        DocumentoTemplate curriculo2 = gerenciador.criarDocumentoDoTemplate("curriculo");
        
        System.out.println(" Currículo 1 criado");
        System.out.println(" Currículo 2 criado");
        
        System.out.println("\n Modificando apenas o Currículo 2...");
        // Modifica SOMENTE o segundo
        curriculo2.setTitulo("Currículo Modificado - Pedro Costa");
        curriculo2.setCorPrimaria("#FF0000");
        curriculo2.setCorSecundaria("#CC0000");
        curriculo2.setFonte("Comic Sans", "14pt");
        
        System.out.println("\n CURRÍCULO 1 (Original - NÃO modificado):");
        // OBSERVE: currículo 1 continua com valores padrão!
        curriculo1.visualizar();
        
        System.out.println("\n CURRÍCULO 2 (Clone modificado):");
        // Currículo 2 tem as modificações
        curriculo2.visualizar();
        
        // Isso prova que são objetos INDEPENDENTES (clone profundo funcionou!)
    }
    
    // Métodos auxiliares
    private static String centrar(String texto, int largura) {
        int espacos = (largura - texto.length()) / 2;
        return " ".repeat(Math.max(0, espacos)) + texto + 
               " ".repeat(Math.max(0, largura - espacos - texto.length()));
    }
    
    private static void aguardar() {
        System.out.println("\n[Pressione ENTER para continuar...]");
        try {
            System.in.read();
            while (System.in.available() > 0) System.in.read();
        } catch (Exception e) {}
    }
}
