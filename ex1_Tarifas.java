// ==================== PADRÃO STRATEGY ====================
// Interface que define o contrato para todas as estratégias de cálculo
// Usei Strategy porque cada tipo de transporte calcula de forma diferente
interface EstrategiaTransporte {
    double calcularTarifa(DadosEnvio dados);
    String getTipoTransporte();
}

// Classe simples para encapsular os dados do envio
// Criei ela para não ficar passando 3 parâmetros separados toda hora
class DadosEnvio {
    private double distanciaKm;
    private double pesoKg;
    private double volumeM3;
    
    public DadosEnvio(double distanciaKm, double pesoKg, double volumeM3) {
        this.distanciaKm = distanciaKm;
        this.pesoKg = pesoKg;
        this.volumeM3 = volumeM3;
    }
    
    // Getters para acessar os dados encapsulados
    public double getDistanciaKm() { return distanciaKm; }
    public double getPesoKg() { return pesoKg; }
    public double getVolumeM3() { return volumeM3; }
}

// Estratégia concreta para transporte terrestre
// Calcula baseado na distância (faz sentido: quanto mais longe, mais caro)
class TransporteTerrestre implements EstrategiaTransporte {
    // Constantes para não ter "número mágico" no código
    private static final double TARIFA_BASE = 50.0;
    private static final double CUSTO_POR_KM = 2.5;
    
    @Override
    public double calcularTarifa(DadosEnvio dados) {
        // Fórmula: tarifa base + (distância * custo por km)
        return TARIFA_BASE + (dados.getDistanciaKm() * CUSTO_POR_KM);
    }
    
    @Override
    public String getTipoTransporte() {
        return "Terrestre";
    }
}

// Estratégia para transporte aéreo
// Usa peso porque avião cobra mais por peso da carga
class TransporteAereo implements EstrategiaTransporte {
    // Tarifa base maior porque avião é mais caro
    private static final double TARIFA_BASE = 200.0;
    private static final double CUSTO_POR_KG = 15.0;
    
    @Override
    public double calcularTarifa(DadosEnvio dados) {
        // Fórmula: tarifa base + (peso * custo por kg)
        return TARIFA_BASE + (dados.getPesoKg() * CUSTO_POR_KG);
    }
    
    @Override
    public String getTipoTransporte() {
        return "Aéreo";
    }
}

// Estratégia para transporte marítimo
// Usa volume porque navio cobra pelo espaço ocupado (m³)
class TransporteMaritimo implements EstrategiaTransporte {
    private static final double TARIFA_BASE = 100.0;
    private static final double CUSTO_POR_M3 = 30.0;
    
    @Override
    public double calcularTarifa(DadosEnvio dados) {
        // Fórmula: tarifa base + (volume * custo por m³)
        return TARIFA_BASE + (dados.getVolumeM3() * CUSTO_POR_M3);
    }
    
    @Override
    public String getTipoTransporte() {
        return "Marítimo";
    }
}

// Classe Context do padrão Strategy
// Ela mantém a estratégia atual e delega o cálculo pra ela
class CalculadoraTarifa {
    // Guarda qual estratégia está sendo usada no momento
    private EstrategiaTransporte estrategia;
    
    // Permite trocar a estratégia em tempo de execução (isso é o legal do Strategy!)
    public void setEstrategia(EstrategiaTransporte estrategia) {
        this.estrategia = estrategia;
    }
    
    // Delega o cálculo para a estratégia configurada
    public double calcular(DadosEnvio dados) {
        // Validação básica: não pode calcular sem ter uma estratégia definida
        if (estrategia == null) {
            throw new IllegalStateException("Estratégia de transporte não definida");
        }
        // Aqui acontece a mágica: chama o método da estratégia atual
        return estrategia.calcularTarifa(dados);
    }
    
    public String getTipoTransporteAtual() {
        return estrategia != null ? estrategia.getTipoTransporte() : "Nenhum";
    }
}

// Classe principal para testar o sistema
public class ex1_Tarifas {
    public static void main(String[] args) {
        // Cria um envio de exemplo com dados fictícios
        DadosEnvio envio = new DadosEnvio(500.0, 25.0, 3.5);
        
        // Cria a calculadora (context do Strategy)
        CalculadoraTarifa calculadora = new CalculadoraTarifa();
        
        // Interface visual básica
        System.out.println("=".repeat(60));
        System.out.println("          SISTEMA DE CÁLCULO DE TARIFAS");
        System.out.println("=".repeat(60));
        System.out.println("\nDados do envio:");
        System.out.printf("  Distância: %.2f km\n", envio.getDistanciaKm());
        System.out.printf("  Peso: %.2f kg\n", envio.getPesoKg());
        System.out.printf("  Volume: %.2f m³\n", envio.getVolumeM3());
        System.out.println("\n" + "-".repeat(60));
        System.out.println("CÁLCULO DE TARIFAS POR MODALIDADE:");
        System.out.println("-".repeat(60));
        
        // Testa com transporte terrestre
        // Veja como é fácil trocar: só uso setEstrategia()
        calculadora.setEstrategia(new TransporteTerrestre());
        System.out.printf("Transporte %s: R$ %.2f\n",
            calculadora.getTipoTransporteAtual(),
            calculadora.calcular(envio));
        
        // Troca para aéreo - mesmo código, resultado diferente!
        calculadora.setEstrategia(new TransporteAereo());
        System.out.printf("Transporte %s: R$ %.2f\n",
            calculadora.getTipoTransporteAtual(),
            calculadora.calcular(envio));
        
        // Troca para marítimo
        calculadora.setEstrategia(new TransporteMaritimo());
        System.out.printf("Transporte %s: R$ %.2f\n",
            calculadora.getTipoTransporteAtual(),
            calculadora.calcular(envio));
        
        System.out.println("=".repeat(60));
    }
}

