package service;


import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import connection.Banco;


public class Visualizacao {
	static private Banco post = new Banco();
	static private PreparedStatement ps;
	static private ResultSet rs;
	public static void atualizarInstalador(String titulo, String texto, int linhas, int colunas) {
	    // 1. Cria a área de texto com o scroll
	    JTextArea textArea = new JTextArea(linhas, colunas);
	    textArea.setText(texto);
	    textArea.setEditable(false);
	    textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
	    textArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
	    textArea.setLineWrap(true);
	    textArea.setWrapStyleWord(true);


	    JScrollPane scrollPane = new JScrollPane(textArea);
	    scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
	    scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
	    scrollPane.setPreferredSize(new Dimension(350, 250));


	    // 2. Cria os campos de texto para o ID do agendamento e o novo instalador
	    JTextField txtId = new JTextField(10);
	    JTextField txtInst = new JTextField(10);


	    // 3. Monta o painel principal
	    JPanel panel = new JPanel();
	    panel.setLayout(new BorderLayout(5, 5));
	    panel.add(scrollPane, BorderLayout.CENTER);


	    JPanel painelInput = new JPanel(new FlowLayout(FlowLayout.LEFT));
	    painelInput.add(new JLabel("ID do Agendamento:"));
	    painelInput.add(txtId);
	    painelInput.add(new JLabel("Novo instalador:"));
	    painelInput.add(txtInst);
	    panel.add(painelInput, BorderLayout.SOUTH);


	    // 4. Define as opções de botões
	    Object[] botoes = { "Substituir", "Cancelar" };


	    // 5. Exibe a caixa de diálogo customizada
	    int escolha = JOptionPane.showOptionDialog(
	        null,
	        panel,
	        titulo,
	        JOptionPane.DEFAULT_OPTION,
	        JOptionPane.PLAIN_MESSAGE,
	        null,
	        botoes,
	        botoes[0]
	    );


	    if (escolha == JOptionPane.CLOSED_OPTION || escolha == 1) {
	        return;
	    }


	    String idDigitado = txtId.getText().trim();
	    String novoInstalador = txtInst.getText().trim();


	    if (idDigitado.isEmpty()) {
	        JOptionPane.showMessageDialog(null, "Por favor, digite o ID do agendamento.", "Aviso", JOptionPane.WARNING_MESSAGE);
	        return;
	    }
	    if (novoInstalador.isEmpty()) {
	        JOptionPane.showMessageDialog(null, "Por favor, digite o nome do novo instalador.", "Aviso", JOptionPane.WARNING_MESSAGE);
	        return;
	    }


	    if (post == null || post.con == null || !post.conC()) {
	        JOptionPane.showMessageDialog(null, "Erro de conexão com o banco de dados.", "Erro", JOptionPane.ERROR_MESSAGE);
	        return;
	    }


	    try {
	        int idAgendamento = Integer.parseInt(idDigitado);


	        String nomeOficialInstalador = null;
	        String sqlCheck = "SELECT nome FROM public.instalador WHERE LOWER(nome) = LOWER(?)";
	        try (PreparedStatement psCheck = post.con.prepareStatement(sqlCheck)) {
	            psCheck.setString(1, novoInstalador);
	            try (ResultSet rsCheck = psCheck.executeQuery()) {
	                if (rsCheck.next()) {
	                    nomeOficialInstalador = rsCheck.getString("nome");
	                }
	            }
	        }


	        if (nomeOficialInstalador == null) {
	            JOptionPane.showMessageDialog(
	                null,
	                "Instalador '" + novoInstalador + "' não encontrado no cadastro.",
	                "Aviso",
	                JOptionPane.WARNING_MESSAGE
	            );
	            return;
	        }


	        String sqlUpd = "UPDATE public.agendamento SET instalador = ? WHERE id_agendamento = ?";
	        int linhasAfetadas;
	        try (PreparedStatement psUpd = post.con.prepareStatement(sqlUpd)) {
	            psUpd.setString(1, nomeOficialInstalador);
	            psUpd.setInt(2, idAgendamento);
	            linhasAfetadas = psUpd.executeUpdate();
	        }


	        if (linhasAfetadas > 0) {
	            String sqlDisp = "UPDATE public.instalador SET disponibilidade = false WHERE nome = ?";
	            try (PreparedStatement psDisp = post.con.prepareStatement(sqlDisp)) {
	                psDisp.setString(1, nomeOficialInstalador);
	                psDisp.executeUpdate();
	            }


	            JOptionPane.showMessageDialog(
	                null,
	                "Instalador do agendamento " + idAgendamento + " atualizado para '" + nomeOficialInstalador + "' com sucesso!"
	            );
	        } else {
	            JOptionPane.showMessageDialog(
	                null,
	                "Nenhum agendamento encontrado com o ID " + idAgendamento + ".",
	                "Aviso",
	                JOptionPane.WARNING_MESSAGE
	            );
	        }
	    } catch (NumberFormatException e) {
	        JOptionPane.showMessageDialog(null, "O ID digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
	    } catch (SQLException e) {
	        JOptionPane.showMessageDialog(null, "Erro na operação do banco de dados: " + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
	    }
	}
	
	public static void exibirPainelScroll(String titulo, String texto, int linhas, int colunas) {
        JTextArea textArea = new JTextArea(linhas, colunas);
        textArea.setText(texto);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8)); 
        
        // === ADICIONE ESTAS DUAS LINHAS AQUI ===
        textArea.setLineWrap(true);       // Ativa a quebra automática de linha
        textArea.setWrapStyleWord(true);   // Garante que a quebra ocorra entre palavras inteiras (sem cortar sílabas)
        // ======================================
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        JOptionPane.showMessageDialog(null, scrollPane, titulo, JOptionPane.INFORMATION_MESSAGE);
    }
	 
	public static String pedirDados(String mensagem) {
        while (true) {
            String dado = JOptionPane.showInputDialog(null, mensagem);
            if (dado == null) {
                return null;
            }
            if (!dado.trim().isEmpty()) {
                return dado.trim();
            }
            JOptionPane.showMessageDialog(
                    null,
                    "O campo não pode ficar vazio!",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
	 
	 public static void gerenciarPedidos(String titulo, String texto, int linhas, int colunas) {
	        // 1. Cria a área de texto com o scroll
	        JTextArea textArea = new JTextArea(linhas, colunas);
	        textArea.setText(texto);
	        textArea.setEditable(false);
	        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
	        textArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
	        textArea.setLineWrap(true);
	        textArea.setWrapStyleWord(true);
	        
	        JScrollPane scrollPane = new JScrollPane(textArea);
	        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
	        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
	        scrollPane.setPreferredSize(new Dimension(350, 250));


	        // 2. Cria um campo de texto (JTextField) para o usuário digitar o ID do pedido
	        JTextField txtIdPedido = new JTextField(10);
	        
	        // 3. Monta o painel principal
	        JPanel panel = new JPanel();
	        panel.setLayout(new BorderLayout(5, 5));
	        panel.add(scrollPane, BorderLayout.CENTER);
	        
	        JPanel painelInput = new JPanel(new FlowLayout(FlowLayout.LEFT));
	        painelInput.add(new JLabel("ID do Pedido:"));
	        painelInput.add(txtIdPedido);
	        
	        panel.add(painelInput, BorderLayout.SOUTH);


	        // 4. Define as opções de botões
	        Object[] botoes = { "Aprovar", "Desaprovar", "Cancelar" };


	        // 5. Exibe a caixa de diálogo customizada
	        int escolha = JOptionPane.showOptionDialog(
	            null, 
	            panel, 
	            titulo, 
	            JOptionPane.DEFAULT_OPTION, 
	            JOptionPane.PLAIN_MESSAGE, 
	            null, 
	            botoes, 
	            botoes[0]
	        );


	        // Se o usuário fechou a janela ou clicou em Cancelar, encerra o método
	        if (escolha == JOptionPane.CLOSED_OPTION || escolha == 2) {
	            return;
	        }


	        String idDigitado = txtIdPedido.getText().trim();


	        // Valida se digitou algo antes de prosseguir
	        if (idDigitado.isEmpty()) {
	            JOptionPane.showMessageDialog(null, "Por favor, digite o ID do pedido.", "Aviso", JOptionPane.WARNING_MESSAGE);
	            return;
	        }


	        try {
	            int idPedidoInt = Integer.parseInt(idDigitado); // Converte o texto para int de forma segura


	            // Verifica se a conexão com o banco está ativa
	            if (post != null && post.conC() && post.con != null) {
	                PreparedStatement ps = null;


	                if (escolha == 0) {
	                    String sql = "UPDATE pedido SET aprovacao = true WHERE id_pedido = ?";
	                    ps = post.con.prepareStatement(sql);
	                    ps.setInt(1, idPedidoInt);
	                    ps.execute();
	                    ps.close();
	                    JOptionPane.showMessageDialog(null, "Pedido " + idPedidoInt + " aprovado com sucesso!");


	                } else if (escolha == 1) {
	                    int confirm = JOptionPane.showConfirmDialog(null, "Tem certeza que deseja desaprovar o pedido " + idPedidoInt + "?", "Confirmação", JOptionPane.YES_NO_OPTION);
	                    if (confirm == JOptionPane.YES_OPTION) {
	                        String sql = "UPDATE pedido SET aprovacao = false WHERE id_pedido = ?";
	                        ps = post.con.prepareStatement(sql);
	                        ps.setInt(1, idPedidoInt);
	                        ps.execute();
	                        ps.close();
	                        JOptionPane.showMessageDialog(null, "Pedido " + idPedidoInt + " desaprovado com sucesso!");
	                    }
	                }
	            } else {
	                JOptionPane.showMessageDialog(null, "Erro de conexão com o banco de dados.", "Erro", JOptionPane.ERROR_MESSAGE);
	            }


	        } catch (NumberFormatException e) {
	            JOptionPane.showMessageDialog(null, "O id digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
	        } catch (SQLException e) {
	            JOptionPane.showMessageDialog(null, "Erro na operação do banco de dados: " + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
	        }
	    }
	 
	    public static String adicionarEntregadoraoPedido(String titulo, StringBuilder msg, int linhas, int colunas) {


	        JTextArea textArea = new JTextArea(linhas, colunas);
	        textArea.setText(msg.toString());
	        textArea.setEditable(false);
	        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
	        textArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
	        textArea.setLineWrap(true);
	        textArea.setWrapStyleWord(true);


	        JScrollPane scrollPane = new JScrollPane(textArea);
	        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
	        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
	        scrollPane.setPreferredSize(new Dimension(350, 250));


	        JTextField txtNome = new JTextField(10);


	        JPanel panel = new JPanel();
	        panel.setLayout(new BorderLayout(5, 5));
	        panel.add(scrollPane, BorderLayout.CENTER);


	        JPanel painelInput = new JPanel(new FlowLayout(FlowLayout.LEFT));
	        painelInput.add(new JLabel("Nome do entregador:"));
	        painelInput.add(txtNome);
	        panel.add(painelInput, BorderLayout.SOUTH);


	        Object[] botoes = { "Adicionar", "Cancelar" };


	        while (true) {
	            int escolha = JOptionPane.showOptionDialog(
	                null,
	                panel,
	                titulo,
	                JOptionPane.DEFAULT_OPTION,
	                JOptionPane.PLAIN_MESSAGE,
	                null,
	                botoes,
	                botoes[0]
	            );


	            if (escolha == JOptionPane.CLOSED_OPTION || escolha == 1) {
	                return null;
	            }


	            String nomeDigitado = txtNome.getText().trim();
	            if (nomeDigitado.isEmpty()) {
	                JOptionPane.showMessageDialog(null, "Por favor, digite o nome do entregador.", "Aviso", JOptionPane.WARNING_MESSAGE);
	                continue;
	            }


	            StatusEntregador status = verificarStatusEntregador(nomeDigitado);
	            if (status == StatusEntregador.NAO_ENCONTRADO) {
	                JOptionPane.showMessageDialog(null, "Entregador não encontrado. Tente novamente.", "Aviso", JOptionPane.WARNING_MESSAGE);
	                continue;
	            }
	            if (status == StatusEntregador.INDISPONIVEL) {
	                JOptionPane.showMessageDialog(null, "Esse entregador não está disponível! Escolha outro.", "Aviso", JOptionPane.WARNING_MESSAGE);
	                continue;
	            }


	            JOptionPane.showMessageDialog(null, "Entregador " + nomeDigitado + " selecionado com sucesso!");
	            return nomeDigitado;
	        }
	    }
	    
	    private enum StatusEntregador {
	        DISPONIVEL,
	        INDISPONIVEL,
	        NAO_ENCONTRADO
	    }


	    private static StatusEntregador verificarStatusEntregador(String nome) {
	        if (post == null || !post.conC() || post.con == null) {
	            return StatusEntregador.NAO_ENCONTRADO;
	        }
	        String sql = "SELECT disponibilidade FROM public.entregadores WHERE nome = ?";
	        try (PreparedStatement ps = post.con.prepareStatement(sql)) {
	            ps.setString(1, nome);
	            try (ResultSet rs = ps.executeQuery()) {
	                if (!rs.next()) {
	                    return StatusEntregador.NAO_ENCONTRADO;
	                }
	                return rs.getBoolean("disponibilidade")
	                    ? StatusEntregador.DISPONIVEL
	                    : StatusEntregador.INDISPONIVEL;
	            }
	        } catch (SQLException e) {
	            JOptionPane.showMessageDialog(null, "Erro ao verificar entregador!");
	            return StatusEntregador.NAO_ENCONTRADO;
	        }
	    }
	    
	    public static void atualizarEntregador(String titulo, String texto, int linhas, int colunas) {
	        JTextArea textArea = new JTextArea(linhas, colunas);
	        textArea.setText(texto);
	        textArea.setEditable(false);
	        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
	        textArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
	        textArea.setLineWrap(true);
	        textArea.setWrapStyleWord(true);


	        JScrollPane scrollPane = new JScrollPane(textArea);
	        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
	        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
	        scrollPane.setPreferredSize(new Dimension(350, 250));


	        JTextField txtId = new JTextField(10);
	        JTextField txtEnt = new JTextField(10);


	        JPanel panel = new JPanel(new BorderLayout(5, 5));
	        panel.add(scrollPane, BorderLayout.CENTER);


	        JPanel painelInput = new JPanel(new FlowLayout(FlowLayout.LEFT));
	        painelInput.add(new JLabel("ID do Agendamento:"));
	        painelInput.add(txtId);
	        painelInput.add(new JLabel("Novo entregador:"));
	        painelInput.add(txtEnt);
	        panel.add(painelInput, BorderLayout.SOUTH);


	        Object[] botoes = { "Substituir", "Cancelar" };


	        int escolha = JOptionPane.showOptionDialog(
	            null,
	            panel,
	            titulo,
	            JOptionPane.DEFAULT_OPTION,
	            JOptionPane.PLAIN_MESSAGE,
	            null,
	            botoes,
	            botoes[0]
	        );


	        if (escolha == JOptionPane.CLOSED_OPTION || escolha == 1) {
	            return;
	        }


	        String idDigitado = txtId.getText().trim();
	        String novoEntregador = txtEnt.getText().trim();


	        if (idDigitado.isEmpty()) {
	            JOptionPane.showMessageDialog(null, "Por favor, digite o ID do agendamento.", "Aviso", JOptionPane.WARNING_MESSAGE);
	            return;
	        }
	        if (novoEntregador.isEmpty()) {
	            JOptionPane.showMessageDialog(null, "Por favor, digite o nome do novo entregador.", "Aviso", JOptionPane.WARNING_MESSAGE);
	            return;
	        }


	        if (post == null || post.con == null || !post.conC()) {
	            JOptionPane.showMessageDialog(null, "Erro de conexão com o banco de dados.", "Erro", JOptionPane.ERROR_MESSAGE);
	            return;
	        }


	        try {
	            int idAgendamento = Integer.parseInt(idDigitado);


	            // Garante que o entregador existe na tabela entregadores e pega o nome exato para respeitar a FK
	            String nomeOficialEntregador = null;
	            String sqlCheck = "SELECT nome FROM public.entregadores WHERE LOWER(nome) = LOWER(?)";
	            try (PreparedStatement psCheck = post.con.prepareStatement(sqlCheck)) {
	                psCheck.setString(1, novoEntregador);
	                try (ResultSet rsCheck = psCheck.executeQuery()) {
	                    if (rsCheck.next()) {
	                        nomeOficialEntregador = rsCheck.getString("nome");
	                    }
	                }
	            }


	            if (nomeOficialEntregador == null) {
	                JOptionPane.showMessageDialog(
	                    null,
	                    "Entregador '" + novoEntregador + "' não encontrado no cadastro.",
	                    "Aviso",
	                    JOptionPane.WARNING_MESSAGE
	                );
	                return;
	            }


	            String sqlUpd = "UPDATE public.agendamento SET entregador = ? WHERE id_agendamento = ?";
	            int linhasAfetadas;
	            try (PreparedStatement psUpd = post.con.prepareStatement(sqlUpd)) {
	                psUpd.setString(1, nomeOficialEntregador);
	                psUpd.setInt(2, idAgendamento);
	                linhasAfetadas = psUpd.executeUpdate();
	            }


	            if (linhasAfetadas > 0) {
	                // Marca o novo entregador como indisponível (alocado)
	                String sqlDisp = "UPDATE public.entregadores SET disponibilidade = false WHERE nome = ?";
	                try (PreparedStatement psDisp = post.con.prepareStatement(sqlDisp)) {
	                    psDisp.setString(1, nomeOficialEntregador);
	                    psDisp.executeUpdate();
	                }


	                JOptionPane.showMessageDialog(
	                    null,
	                    "Entregador do agendamento " + idAgendamento + " atualizado para '" + nomeOficialEntregador + "' com sucesso!"
	                );
	            } else {
	                JOptionPane.showMessageDialog(
	                    null,
	                    "Nenhum agendamento encontrado com o ID " + idAgendamento + ".",
	                    "Aviso",
	                    JOptionPane.WARNING_MESSAGE
	                );
	            }
	        } catch (NumberFormatException e) {
	            JOptionPane.showMessageDialog(null, "O ID digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
	        } catch (SQLException e) {
	            JOptionPane.showMessageDialog(null, "Erro na operação do banco de dados: " + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
	        }
	    }
	    
	    public static String adicionarInstaladoraoPedido(String titulo, StringBuilder texto, int linhas, int colunas) {
	    	JTextArea textArea = new JTextArea(linhas, colunas);
	        textArea.setText(texto.toString());
	        textArea.setEditable(false);
	        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
	        textArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
	        textArea.setLineWrap(true);
	        textArea.setWrapStyleWord(true);


	        JScrollPane scrollPane = new JScrollPane(textArea);
	        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
	        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
	        scrollPane.setPreferredSize(new Dimension(350, 250));


	        JTextField txtNome = new JTextField(10);


	        JPanel panel = new JPanel();
	        panel.setLayout(new BorderLayout(5, 5));
	        panel.add(scrollPane, BorderLayout.CENTER);


	        JPanel painelInput = new JPanel(new FlowLayout(FlowLayout.LEFT));
	        painelInput.add(new JLabel("Nome do instalador:"));
	        painelInput.add(txtNome);
	        panel.add(painelInput, BorderLayout.SOUTH);


	        Object[] botoes = { "Adicionar", "Cancelar" };


	        while (true) {
	            int escolha = JOptionPane.showOptionDialog(
	                null,
	                panel,
	                titulo,
	                JOptionPane.DEFAULT_OPTION,
	                JOptionPane.PLAIN_MESSAGE,
	                null,
	                botoes,
	                botoes[0]
	            );


	            if (escolha == JOptionPane.CLOSED_OPTION || escolha == 1) {
	                return null;
	            }


	            String nomeDigitado = txtNome.getText().trim();
	            if (nomeDigitado.isEmpty()) {
	                JOptionPane.showMessageDialog(null, "Por favor, digite o nome do instalador.", "Aviso", JOptionPane.WARNING_MESSAGE);
	                continue;
	            }


	            StatusInstalador status = verificarStatusInstalador(nomeDigitado);
	            if (status == StatusInstalador.NAO_ENCONTRADO) {
	                JOptionPane.showMessageDialog(null, "Instalador não encontrado. Tente novamente.", "Aviso", JOptionPane.WARNING_MESSAGE);
	                continue;
	            }
	            if (status == StatusInstalador.INDISPONIVEL) {
	                JOptionPane.showMessageDialog(null, "Esse instalador não está disponível! Escolha outro.", "Aviso", JOptionPane.WARNING_MESSAGE);
	                continue;
	            }


	            JOptionPane.showMessageDialog(null, "Instalador " + nomeDigitado + " selecionado com sucesso!");
	            return nomeDigitado;
	        }
	    }
	    
	    private enum StatusInstalador {
	        DISPONIVEL,
	        INDISPONIVEL,
	        NAO_ENCONTRADO
	    }
	    
	    private static StatusInstalador verificarStatusInstalador(String nome) {
	        if (post == null || !post.conC() || post.con == null) {
	            return StatusInstalador.NAO_ENCONTRADO;
	        }
	        String sql = "SELECT disponibilidade FROM instalador WHERE nome = ?";
	        try (PreparedStatement ps = post.con.prepareStatement(sql)) {
	            ps.setString(1, nome);
	            try (ResultSet rs = ps.executeQuery()) {
	                if (!rs.next()) {
	                    return StatusInstalador.NAO_ENCONTRADO;
	                }
	                return rs.getBoolean("disponibilidade")
	                    ? StatusInstalador.DISPONIVEL
	                    : StatusInstalador.INDISPONIVEL;
	            }
	        } catch (SQLException e) {
	            JOptionPane.showMessageDialog(null, "Erro ao verificar instalador!");
	            return StatusInstalador.NAO_ENCONTRADO;
	        }
	    }
}


