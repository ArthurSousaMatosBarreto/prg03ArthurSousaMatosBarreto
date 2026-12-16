package br.com.ifba.curso.view;

import br.com.ifba.curso.controller.CursoIController;
import br.com.ifba.curso.dto.CursoListagemDTO;
import br.com.ifba.departamento.controller.DepartamentoIController;
import br.com.ifba.departamento.entity.Departamento;
import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.usuario.controller.UsuarioIController;
import br.com.ifba.usuario.entity.Curso;
import br.com.ifba.usuario.entity.TipoUsuario;
import br.com.ifba.usuario.entity.Usuario;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Tela de CRUD de cursos: formulario no topo e tabela embaixo.
 * @author Arthur
 */
@Slf4j
@org.springframework.stereotype.Component
public class TelaCurso extends JFrame {

    private final CursoIController cursoController;
    private final UsuarioIController usuarioController;
    private final DepartamentoIController departamentoController;

    private final JTextField txtNome = new JTextField(22);
    private final JTextField txtCarga = new JTextField(6);
    private final JComboBox<Usuario> cmbProfessor = new JComboBox<>();
    private final JComboBox<Departamento> cmbDepartamento = new JComboBox<>();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Carga horária", "Professor", "Departamento"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private Long idSelecionado; // null = cadastro novo

    public TelaCurso(CursoIController cursoController, UsuarioIController usuarioController,
                     DepartamentoIController departamentoController) {
        this.cursoController = cursoController;
        this.usuarioController = usuarioController;
        this.departamentoController = departamentoController;

        setTitle("Cursos");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // o combo mostra so o nome (a opcao null aparece como "(nenhum)")
        cmbProfessor.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor,
                    int indice, boolean selecionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
                setText(valor instanceof Usuario u ? u.getNome() : "(nenhum)");
                return this;
            }
        });
        cmbDepartamento.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor,
                    int indice, boolean selecionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
                setText(valor instanceof Departamento d ? d.getNome() : "(nenhum)");
                return this;
            }
        });

        add(criarFormulario(), BorderLayout.NORTH);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherDaLinha();
            }
        });
        add(new JScrollPane(tabela), BorderLayout.CENTER);
    }

    // sempre que a tela abre, recarrega os dados do banco
    @Override
    public void setVisible(boolean visivel) {
        if (visivel) {
            recarregar();
        }
        super.setVisible(visivel);
    }

    // duas linhas: campos em cima e botoes embaixo (assim nada e cortado em janela estreita)
    private JPanel criarFormulario() {
        JPanel campos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        campos.add(new JLabel("Nome:"));
        campos.add(txtNome);
        campos.add(new JLabel("Carga horária:"));
        campos.add(txtCarga);
        campos.add(new JLabel("Professor:"));
        campos.add(cmbProfessor);
        campos.add(new JLabel("Departamento:"));
        campos.add(cmbDepartamento);

        JButton btnSalvar = new JButton("Salvar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnNovo = new JButton("Novo");
        btnSalvar.addActionListener(e -> salvar());
        btnExcluir.addActionListener(e -> excluir());
        btnNovo.addActionListener(e -> limpar());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);
        botoes.add(btnNovo);

        JPanel painel = new JPanel(new BorderLayout());
        painel.add(campos, BorderLayout.NORTH);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private void recarregar() {
        cmbProfessor.removeAllItems();
        cmbProfessor.addItem(null); // opcao "(nenhum)"
        usuarioController.findAll().stream()
                .filter(u -> u.getTipoUsuario() == TipoUsuario.PROFESSOR)
                .forEach(cmbProfessor::addItem);

        cmbDepartamento.removeAllItems();
        cmbDepartamento.addItem(null);
        departamentoController.findAll().forEach(cmbDepartamento::addItem);

        modelo.setRowCount(0);
        for (CursoListagemDTO c : cursoController.listarParaTabela()) {
            modelo.addRow(new Object[]{c.id(), c.nome(), c.cargaHoraria(),
                c.professor(), c.departamento()});
        }
    }

    private void preencherDaLinha() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }
        idSelecionado = (Long) modelo.getValueAt(linha, 0);
        Curso curso = cursoController.findById(idSelecionado);
        txtNome.setText(curso.getNome());
        txtCarga.setText(String.valueOf(curso.getCargaHoraria()));
        cmbProfessor.setSelectedItem(curso.getProfessor());
        cmbDepartamento.setSelectedItem(curso.getDepartamento());
    }

    private void salvar() {
        try {
            int carga = Integer.parseInt(txtCarga.getText().trim());
            Curso curso = idSelecionado == null ? new Curso() : cursoController.findById(idSelecionado);
            curso.setNome(txtNome.getText().trim());
            curso.setCargaHoraria(carga);
            curso.setProfessor((Usuario) cmbProfessor.getSelectedItem());
            curso.setDepartamento((Departamento) cmbDepartamento.getSelectedItem());

            if (idSelecionado == null) {
                cursoController.save(curso);
            } else {
                cursoController.update(curso);
            }

            JOptionPane.showMessageDialog(this, "Curso salvo com sucesso!");
            limpar();
            recarregar();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Carga horária deve ser um número inteiro.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            log.error("Falha ao salvar curso", e);
            JOptionPane.showMessageDialog(this, "Não foi possível salvar o curso.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        if (idSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um curso na tabela.");
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this, "Excluir este curso?",
                "Confirmação", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            cursoController.delete(cursoController.findById(idSelecionado));
            limpar();
            recarregar();
        } catch (DataIntegrityViolationException e) {
            JOptionPane.showMessageDialog(this,
                    "Este curso tem matrículas ou disciplinas e não pode ser excluído.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            log.error("Falha ao excluir curso", e);
            JOptionPane.showMessageDialog(this, "Não foi possível excluir o curso.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpar() {
        idSelecionado = null;
        txtNome.setText("");
        txtCarga.setText("");
        cmbProfessor.setSelectedItem(null);
        cmbDepartamento.setSelectedItem(null);
        tabela.clearSelection();
    }
}
