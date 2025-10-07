// ==================== PADRÃO FACTORY METHOD ====================
// Interface que define o contrato para todos os processadores de pagamento
// Todos processadores precisam saber processar, validar e dizer qual tipo são
interface ProcessadorPagamento {
    void processar(double valor);
    void validar();
    String getTipoPagamento();
}

// Processador concreto para Cartão de Crédito
// Cada processador implementa a interface do seu jeito
class ProcessadorCartaoCredito implements ProcessadorPagamento {
    @Override
    public void processar(double valor) {
        // Simula o fluxo de pagamento com cartão
        System.out.println("Processando pagamento com Cartão de Crédito...");
        System.out.printf("   Valor: R$ %.2f\n", valor);
        System.out.println("   Conectando com operadora...");
        System.out.println("   Transação aprovada!");
    }
    
    @Override
    public void validar() {
        // Simula validação de dados do cartão (CVV, validade, etc)
        System.out.println("   Validando dados do cartão...");
        System.out.println("   Cartão válido.");
    }
    
    @Override
    public String getTipoPagamento() {
        return "Cartão de Crédito";
    }
}

// Processador para Boleto Bancário
// Processo completamente diferente do cartão, mas mesma interface
class ProcessadorBoleto implements ProcessadorPagamento {
    @Override
    public void processar(double valor) {
        // Boleto tem processo diferente: gera código de barras
        System.out.println("Gerando Boleto Bancário...");
        System.out.printf("   Valor: R$ %.2f\n", valor);
        System.out.println("   Código de barras: 34191.79001 01043.510047 91020.150008");
        System.out.println("   Boleto enviado por email.");
    }
    
    @Override
    public void validar() {
        // Validação de boleto é diferente (dados do cliente, banco, etc)
        System.out.println("   Validando dados do boleto...");
        System.out.println("   Dados válidos para emissão.");
    }
    
    @Override
    public String getTipoPagamento() {
        return "Boleto Bancário";
    }
}

// Processador para PIX
// Mais moderno, processo instantâneo
class ProcessadorPix implements ProcessadorPagamento {
    @Override
    public void processar(double valor) {
        // PIX gera QR Code para pagamento instantâneo
        System.out.println("Iniciando pagamento via PIX...");
        System.out.printf("   Valor: R$ %.2f\n", valor);
        System.out.println("   QR Code gerado.");
        System.out.println("   Pagamento confirmado!");
    }
    
    @Override
    public void validar() {
        // Validação da chave PIX (CPF, email, telefone, etc)
        System.out.println("   Validando chave PIX...");
        System.out.println("   Chave PIX válida.");
    }
    
    @Override
    public String getTipoPagamento() {
        return "PIX";
    }
}

// AQUI ESTÁ A FACTORY - O CORAÇÃO DO PADRÃO!
// Ela é responsável por criar os processadores corretos
class FabricaProcessadorPagamento {
    
    // Enum para evitar Strings soltas e ter type-safety
    // É melhor usar CARTAO_CREDITO do que "cartao credito" (pode dar erro de digitação)
    public enum TipoPagamento {
        CARTAO_CREDITO,
        BOLETO,
        PIX
    }
    
    // Factory Method principal: recebe tipo e retorna o processador certo
    // O cliente não precisa saber qual new usar, a factory decide por ele
    public static ProcessadorPagamento criarProcessador(TipoPagamento tipo) {
        // Switch centraliza toda a lógica de criação
        // Se precisar mudar como criar, só mudo aqui
        switch (tipo) {
            case CARTAO_CREDITO:
                return new ProcessadorCartaoCredito();
            case BOLETO:
                return new ProcessadorBoleto();
            case PIX:
                return new ProcessadorPix();
            default:
                // Sempre validar entrada para não quebrar o sistema
                throw new IllegalArgumentException("Tipo não suportado: " + tipo);
        }
    }
    
    // Sobrecarga do método: permite criar passando String
    // Útil quando o tipo vem de arquivo config, banco de dados, etc
    public static ProcessadorPagamento criarProcessador(String tipo) {
        try {
            // Converte String para Enum (toUpperCase para não dar erro com case)
            TipoPagamento tipoPagamento = TipoPagamento.valueOf(tipo.toUpperCase().replace(" ", "_"));
            // Reutiliza o método principal
            return criarProcessador(tipoPagamento);
        } catch (IllegalArgumentException e) {
            // Se a String for inválida, lança exceção clara
            throw new IllegalArgumentException("Tipo inválido: " + tipo);
        }
    }
}

// Classe que usa a factory para processar pagamentos
// Ela não sabe (e não precisa saber) como criar os processadores
class SistemaPagamento {
    public void realizarPagamento(FabricaProcessadorPagamento.TipoPagamento tipo, double valor) {
        // Interface visual simples
        System.out.println("\n" + "=".repeat(60));
        System.out.println("             NOVA TRANSAÇÃO");
        System.out.println("=".repeat(60));
        
        // Factory cria o processador certo
        // Eu não preciso saber se é new ProcessadorPix() ou ProcessadorBoleto()
        // A factory decide por mim!
        ProcessadorPagamento processador = FabricaProcessadorPagamento.criarProcessador(tipo);
        
        System.out.println("Meio de pagamento: " + processador.getTipoPagamento());
        System.out.println("-".repeat(60));
        
        // Uso o processador sem me preocupar com qual tipo é
        // Polimorfismo em ação!
        processador.validar();
        processador.processar(valor);
        
        System.out.println("-".repeat(60));
        System.out.println("Transação finalizada.");
        System.out.println("=".repeat(60));
    }
}

// Classe principal para demonstrar o sistema
public class ex2_Pagamentos {
    public static void main(String[] args) {
        SistemaPagamento sistema = new SistemaPagamento();
        
        System.out.println("\n" + "█".repeat(60));
        System.out.println("█" + centrar("PLATAFORMA DE PAGAMENTOS", 58) + "█");
        System.out.println("█".repeat(60));
        
        // Testa com cartão de crédito
        sistema.realizarPagamento(
            FabricaProcessadorPagamento.TipoPagamento.CARTAO_CREDITO, 
            1500.00
        );
        
        // Testa com boleto
        sistema.realizarPagamento(
            FabricaProcessadorPagamento.TipoPagamento.BOLETO, 
            2300.50
        );
        
        // Testa com PIX
        sistema.realizarPagamento(
            FabricaProcessadorPagamento.TipoPagamento.PIX, 
            850.00
        );
        
        // Demonstra criação com String (tipo vindo de config, por exemplo)
        System.out.println("\n" + "█".repeat(60));
        System.out.println("█" + centrar("CONFIGURAÇÃO DINÂMICA (String)", 58) + "█");
        System.out.println("█".repeat(60));
        
        // Simula tipo vindo de arquivo de configuração
        String tipoConfig = "PIX";
        // Factory aceita String também!
        ProcessadorPagamento proc = FabricaProcessadorPagamento.criarProcessador(tipoConfig);
        System.out.println("\nTipo configurado: " + proc.getTipoPagamento());
        proc.validar();
        proc.processar(500.00);
    }
    
    // Método auxiliar para centralizar texto (pura formatação)
    private static String centrar(String texto, int largura) {
        int espacos = (largura - texto.length()) / 2;
        return " ".repeat(espacos) + texto + " ".repeat(largura - espacos - texto.length());
    }
}

