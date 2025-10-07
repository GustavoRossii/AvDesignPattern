import java.util.*;

// ==================== PADRÃO OBSERVER ====================
// Interface Observer: define o contrato para quem quer ser notificado
// Qualquer classe que implementar isso pode receber notificações
interface Observer {
    void atualizar(String topico, String titulo, String conteudo);
    String getNome();
}

// Interface Subject: define o contrato para quem notifica (o "observado")
// É quem mantém a lista de observadores e avisa quando algo acontece
interface Subject {
    void inscrever(Observer observer);      // Adiciona um observador
    void desinscrever(Observer observer);   // Remove um observador
    void notificar(String titulo, String conteudo);  // Avisa todos os observadores
}

// Concrete Observer: um leitor que quer receber notícias
// Ele "observa" tópicos de notícias e é notificado quando há novidades
class Leitor implements Observer {
    private String nome;
    private String email;
    
    public Leitor(String nome, String email) {
        this.nome = nome;
        this.email = email;
    }
    
    // Método chamado automaticamente quando há uma nova notícia
    // É aqui que o leitor "reage" à notificação
    @Override
    public void atualizar(String topico, String titulo, String conteudo) {
        // Simula notificação por email/app
        System.out.println("\n   Notificação para " + nome + " (" + email + ")");
        System.out.println("     Tópico: " + topico);
        System.out.println("     Título: " + titulo);
        // Mostra só os primeiros 50 caracteres (resumo)
        System.out.println("     Resumo: " + conteudo.substring(0, Math.min(50, conteudo.length())) + "...");
    }
    
    @Override
    public String getNome() {
        return nome;
    }
}

// Concrete Subject: representa um tópico de notícias (Política, Esportes, etc)
// Ele mantém a lista de leitores inscritos e notifica todos quando publica algo
class TopicoNoticia implements Subject {
    private String nomeTopico;
    // IMPORTANTE: Lista de observadores que serão notificados
    // É aqui que fica guardado "quem está inscrito"
    private List<Observer> observadores;
    
    public TopicoNoticia(String nomeTopico) {
        this.nomeTopico = nomeTopico;
        // Inicializa lista vazia - ninguém inscrito ainda
        this.observadores = new ArrayList<>();
    }
    
    // Adiciona um observador na lista (leitor se inscreve)
    @Override
    public void inscrever(Observer observer) {
        // Verifica se já não está inscrito (evita duplicatas)
        if (!observadores.contains(observer)) {
            observadores.add(observer);
            System.out.println(" " + observer.getNome() + " inscrito em: " + nomeTopico);
        }
    }
    
    // Remove um observador da lista (leitor cancela inscrição)
    @Override
    public void desinscrever(Observer observer) {
        // remove() retorna true se conseguiu remover
        if (observadores.remove(observer)) {
            System.out.println(" " + observer.getNome() + " removido de: " + nomeTopico);
        }
    }
    
    // AQUI ESTÁ A MÁGICA DO OBSERVER!
    // Percorre TODOS os observadores e chama atualizar() em cada um
    // Isso é o "broadcast" - um avisa muitos
    @Override
    public void notificar(String titulo, String conteudo) {
        System.out.println("\n  Notificando " + observadores.size() + " leitores em [" + nomeTopico + "]");
        // Loop que notifica cada observador inscrito
        for (Observer observer : observadores) {
            observer.atualizar(nomeTopico, titulo, conteudo);
        }
    }
    
    // Método público para publicar notícia
    // Quando chama isso, automaticamente todos inscritos são notificados
    public void publicarNoticia(String titulo, String conteudo) {
        System.out.println("\nNOVA NOTÍCIA PUBLICADA!");
        System.out.println("   Tópico: [" + nomeTopico + "]");
        System.out.println("   Título: " + titulo);
        System.out.println("   " + "-".repeat(58));
        // Chama notificar() - que avisa todos os inscritos
        notificar(titulo, conteudo);
    }
    
    public String getNomeTopico() {
        return nomeTopico;
    }
    
    // Útil para debug: quantos leitores estão inscritos?
    public int getNumeroInscritos() {
        return observadores.size();
    }
}

// Classe principal para demonstrar o padrão Observer
public class ex3_Noticias {
    public static void main(String[] args) {
        System.out.println("\n" + "█".repeat(60));
        System.out.println("█" + centrar("SISTEMA DE NOTÍCIAS", 58) + "█");
        System.out.println("█".repeat(60));
        
        // Cria 3 tópicos (Subjects) - são os "observados"
        TopicoNoticia politica = new TopicoNoticia("Política");
        TopicoNoticia esportes = new TopicoNoticia("Esportes");
        TopicoNoticia tecnologia = new TopicoNoticia("Tecnologia");
        
        // Cria 3 leitores (Observers) - são os "observadores"
        Leitor joao = new Leitor("João Silva", "joao@email.com");
        Leitor maria = new Leitor("Maria Santos", "maria@email.com");
        Leitor pedro = new Leitor("Pedro Costa", "pedro@email.com");
        
        // === FASE 1: INSCRIÇÕES ===
        System.out.println("\n" + "=".repeat(60));
        System.out.println("FASE 1: INSCRIÇÕES DE LEITORES");
        System.out.println("=".repeat(60));
        
        // João se inscreve em Política e Tecnologia
        // Ele SÓ receberá notícias desses dois tópicos
        politica.inscrever(joao);
        tecnologia.inscrever(joao);
        
        // Maria só quer saber de Esportes
        esportes.inscrever(maria);
        
        // Pedro é curioso: se inscreve em TODOS os tópicos
        politica.inscrever(pedro);
        esportes.inscrever(pedro);
        tecnologia.inscrever(pedro);

        // Mostra status: quantos inscritos em cada tópico
        System.out.println("\nSTATUS DOS TÓPICOS:");
        System.out.println("  • " + politica.getNomeTopico() + ": " + politica.getNumeroInscritos() + " inscritos");
        System.out.println("  • " + esportes.getNomeTopico() + ": " + esportes.getNumeroInscritos() + " inscritos");
        System.out.println("  • " + tecnologia.getNomeTopico() + ": " + tecnologia.getNumeroInscritos() + " inscritos");
        
        // === FASE 2: PUBLICAÇÕES ===
        System.out.println("\n" + "=".repeat(60));
        System.out.println("FASE 2: PUBLICANDO NOTÍCIAS");
        System.out.println("=".repeat(60));
        
        // Publica notícia de política
        // OBSERVE: Só João e Pedro receberão (são os inscritos em política)
        politica.publicarNoticia(
            "Reforma tributária aprovada no Senado",
            "O Senado Federal aprovou hoje a reforma tributária com ampla maioria. " +
            "A proposta agora segue para sanção presidencial."
        );
        
        aguardar();
        
        // Publica notícia de esportes
        // OBSERVE: Só Maria e Pedro receberão
        esportes.publicarNoticia(
            "Brasil vence Copa do Mundo de Vôlei",
            "A seleção brasileira masculina de vôlei conquistou o título mundial " +
            "após vencer a Polônia por 3 sets a 1."
        );
        
        aguardar();
        
        // Publica notícia de tecnologia
        // OBSERVE: Só João e Pedro receberão
        tecnologia.publicarNoticia(
            "Nova versão do Java lançada com melhorias",
            "A Oracle anunciou o lançamento do Java 25, trazendo melhorias significativas " +
            "em performance e novas funcionalidades para desenvolvedores."
        );
        
        aguardar();
        
        // === FASE 3: DESINSCRIÇÃO ===
        System.out.println("\n" + "=".repeat(60));
        System.out.println("FASE 3: DESINSCRIÇÃO E NOVA PUBLICAÇÃO");
        System.out.println("=".repeat(60));
        
        // João cancela inscrição de política (cansou de política)
        politica.desinscrever(joao);
        
        System.out.println("\nSTATUS ATUALIZADO:");
        System.out.println("  • " + politica.getNomeTopico() + ": " + politica.getNumeroInscritos() + " inscritos");
        
        aguardar();
        
        // Nova notícia de política
        // OBSERVE: Agora só Pedro receberá! João não está mais inscrito
        politica.publicarNoticia(
            "Novas medidas econômicas anunciadas",
            "O governo anuncia pacote de medidas para estimular a economia."
        );
    }
    
    // Método auxiliar para centralizar texto (formatação)
    private static String centrar(String texto, int largura) {
        int espacos = (largura - texto.length()) / 2;
        return " ".repeat(espacos) + texto + " ".repeat(largura - espacos - texto.length());
    }
    
    // Método auxiliar para pausar execução e deixar usuário ler
    private static void aguardar() {
        System.out.println("\n[Pressione ENTER para continuar...]");
        try {
            System.in.read();
            // Limpa buffer do teclado
            while (System.in.available() > 0) System.in.read();
        } catch (Exception e) {
            // Ignora exceção (apenas para pausar)
        }
    }
}

