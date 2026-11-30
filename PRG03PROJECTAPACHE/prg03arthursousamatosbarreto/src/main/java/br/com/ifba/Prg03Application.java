package br.com.ifba;

import br.com.ifba.infrastructure.util.JPAUtil;
import br.com.ifba.infrastructure.util.MigracaoBanco;
import br.com.ifba.login.view.TelaLogin;
import java.io.IOException;
import javax.swing.JOptionPane;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class Prg03Application {

    public static void main(String[] args) {
        // 1º: aplica as migrations (antes de qualquer tela), como o main antigo fazia
        try {
            MigracaoBanco.executar();
        } catch (IOException | RuntimeException e) {
            JOptionPane.showMessageDialog(null,
                    "Não foi possível atualizar o banco de dados:\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return; // sem banco atualizado, não abre o sistema
        }

        Runtime.getRuntime().addShutdownHook(new Thread(JPAUtil::fechar));

        // 2º: o Spring cria DAO, Service e Controller e entrega a tela pronta
        ConfigurableApplicationContext context = new SpringApplicationBuilder(Prg03Application.class)
                .headless(false)   // obrigatório em desktop: avisa que há interface gráfica
                .run(args);

        TelaLogin tela = context.getBean(TelaLogin.class);
        java.awt.EventQueue.invokeLater(() -> tela.setVisible(true));
    }
}