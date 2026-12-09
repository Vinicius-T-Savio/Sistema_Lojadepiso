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
import main.TelaInicial;
import service.UsuarioService;
public class FinanceiroService {
   static Banco post = new Banco();
   static UsuarioService userPrt = new UsuarioService();	
   static PreparedStatement ps;
   static ResultSet rs;
//financeiro
   public void aprovarPedido() {
       try {
           if (post != null && post.conC() && post.con != null) {
               String sql = "SELECT id_pedido, vendedor, aprovacao, status_pedido, cliente, " +
                            "data_pedido, valor_total, nomematerial, tipo_atendimento " +
                            "FROM public.pedido ORDER BY data_pedido DESC";
               StringBuilder msgAgend = new StringBuilder();
               msgAgend.append("===============================\n")
                       .append("      Situacao dos pedidos     \n")
                       .append("===============================\n");
               boolean dados = false;
               try (PreparedStatement psLocal = post.con.prepareStatement(sql);
                    ResultSet rsLocal = psLocal.executeQuery()) {
                   while (rsLocal.next()) {
                       dados = true;
                       String materiaisFormatados = "";
                       java.sql.Array arrMat = rsLocal.getArray("nomematerial");
                       if (arrMat != null) {
                           Object[] itens = (Object[]) arrMat.getArray();
                           materiaisFormatados = java.util.Arrays.stream(itens)
                                   .map(String::valueOf)
                                   .collect(java.util.stream.Collectors.joining(", "));
                           arrMat.free();
                       }
                       String tipoAtend = rsLocal.getString("tipo_atendimento");
                       if (tipoAtend == null || tipoAtend.trim().isEmpty()) {
                           tipoAtend = "não informado";
                       }
                       Boolean aprovacaofin = rsLocal.getBoolean("aprovacao");
                       if(aprovacaofin == true) {
                       	continue;
                       }
                       msgAgend.append("> ID PEDIDO: ").append(rsLocal.getInt("id_pedido")).append("\n")
                               .append(" |-- Vendedor: ").append(rsLocal.getInt("vendedor")).append("\n")
                               .append(" |-- Atendimento: ").append(tipoAtend).append("\n")
                               .append(" |-- Aprovacao Financeira: ").append(rsLocal.getBoolean("aprovacao") ? "Aprovado" : "Não aprovado").append("\n")
                               .append(" |-- ID Cliente: ").append(rsLocal.getInt("cliente")).append("\n")
                               .append(" |-- Data Emissao: ").append(rsLocal.getString("data_pedido")).append("\n")
                               .append(" |-- Material: ").append(materiaisFormatados).append("\n")
                               .append(String.format(" |-- Valor: R$ %.2f\n", rsLocal.getDouble("valor_total")))
                               .append("------------------------------\n");
                   }
               }
               if (dados) {
                   gerenciarPedidos("Situacao dos pedidos", msgAgend.toString(), 18, 32);
               } else {
                   JOptionPane.showMessageDialog(null, "Nenhum pedido localizado.");
               }
           }
       } catch (SQLException e) {
           JOptionPane.showMessageDialog(
               null,
               "Erro: Erro no banco de dados\n" + e.getMessage(),
               "Erro SQL",
               JOptionPane.ERROR_MESSAGE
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
       	JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
       }
   }
  
}
