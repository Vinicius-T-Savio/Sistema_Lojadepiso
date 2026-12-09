package service;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import connection.Banco;
import main.TelaInicial;
import service.VendedorService;
public class GestorService {
   static Banco post = new Banco();
   static int utilizaRand;
   static TelaInicial rands = new TelaInicial();
   static PreparedStatement ps;
   static ResultSet rs;
   static UsuarioService userPrt = new UsuarioService();
   static Visualizacao visualizacao = new Visualizacao();
   static PreparedStatement ps1;
   // 1. Resumo Geral do Gestor
   public static void mostrarGestor() {
       try {
           if (post.conC()) {
               StringBuilder msgGestor = new StringBuilder();
               msgGestor.append("================================\n")
                         .append("       PAINEL DO GESTOR         \n")
                         .append("================================\n\n");
               // Consulta de Vendas / Indicadores gerais
               String sql = "SELECT COUNT(*) as total_pedidos, SUM(valor_total) as faturamento FROM pedido";
               PreparedStatement ps = post.con.prepareStatement(sql);
               ResultSet rs = ps.executeQuery();
               if (rs.next()) {
                   msgGestor.append("> Total de Pedidos: ").append(rs.getInt("total_pedidos")).append("\n")
                             .append(String.format("> Faturamento Total: R$ %.2f\n", rs.getDouble("faturamento")));
               }
               rs.close();
               ps.close();
               JOptionPane.showMessageDialog(null, msgGestor.toString(), "Resumo Geral", JOptionPane.INFORMATION_MESSAGE);
               post.con.close();
           }
       } catch (SQLException e) {
       	JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
       }
   }
  
   // 3. CRUD de Usuários gerenciado pelo Gestor
   public static void inserirUser(int id, String nome, String senha, String cargo) {
       try {
           if (post.conC()) {
           	
           	if(cargo.equals("instalador")) {
              	 ps = post.con.prepareStatement("INSERT INTO instalador(nome, qtd_instalacao, disponibilidade) VALUES(?,?,?)");
                   ps.setString(1, nome);
                   ps.setInt(2, 0);
                   ps.setBoolean(3, true);
                   ps.execute();
                   ps.close();
                JOptionPane.showMessageDialog(null, "Usuario de cargo: " + cargo + "adicionando com sucesso!");              
                }else if ("entregador".equalsIgnoreCase(cargo)) {
               	    String sqlCheck = "SELECT 1 FROM public.entregadores WHERE LOWER(nome) = LOWER(?)";
               	    try (PreparedStatement psCheck = post.con.prepareStatement(sqlCheck)) {
               	        psCheck.setString(1, nome);
               	        try (ResultSet rsCheck = psCheck.executeQuery()) {
               	            if (rsCheck.next()) {
               	                JOptionPane.showMessageDialog(null, "Já existe um entregador cadastrado com esse nome!", "Aviso", JOptionPane.WARNING_MESSAGE);
               	                return;
               	            }
               	        }
               	    }
               	    String sqlInsert = "INSERT INTO public.entregadores (id_entregador, nome, disponibilidade) VALUES (?, ?, ?)";
               	    try (PreparedStatement psEnt = post.con.prepareStatement(sqlInsert)) {
               	        psEnt.setInt(1, id);
               	        psEnt.setString(2, nome);
               	        psEnt.setBoolean(3, true);
               	        psEnt.executeUpdate();
               	    }
               	    JOptionPane.showMessageDialog(null, "Entregador cadastrado com sucesso! ID: " + id);
               	}
           	else {
           	PreparedStatement ps1;
               PreparedStatement ps;
               String nome_funcionario;
               int id_funcionario;
               int utilizaRand = userPrt.gerarId(cargo);
               StringBuilder msgFunc = new StringBuilder();
              
               ps = post.con.prepareStatement("INSERT INTO usuario(id_user, nome, senha, cargo) VALUES(?,?,?,?)");
               ps.setInt(1, utilizaRand);
               ps.setString(2, nome);
               ps.setString(3, senha);
               ps.setString(4, cargo);
               ps.execute();
               ps.close();
              
               ps1 = post.con.prepareStatement("SELECT * FROM " + cargo + " WHERE usuario = ?");
               ps1.setInt(1, utilizaRand);
               rs = ps1.executeQuery();
              
               msgFunc.append("=====================\n")
                      .append("Usuário adicionado com sucesso!\n")
                      .append("=====================\n");
                     
               while(rs.next()) {
                   nome_funcionario = rs.getString("nome");
                   id_funcionario = rs.getInt(1);
                   msgFunc.append("Nome do funcionário: ").append(nome).append("\n")
                          .append("ID do funcionário: ").append(id_funcionario).append("\n");
               }
               msgFunc.append("Cargo do funcionário: ").append(cargo);
              
              
             
               ps1.close();
               rs.close();
               JOptionPane.showMessageDialog(null, msgFunc.toString());
           }
              	}
           }catch (SQLException e) {
           	JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
           } catch (NumberFormatException e1) {
           	JOptionPane.showMessageDialog(null, "O id digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
           }
   }
  
   public static void selecionarUser(int id, String nome, String senha, String cargo) {
       try {
           if (post.conC()) {
           	String sql = "SELECT * FROM usuario ORDER BY nome ASC";
               ps = post.con.prepareStatement(sql);
               rs = ps.executeQuery();
              
               StringBuilder msgUser = new StringBuilder();
               msgUser.append("================================\n")
                      .append("       USUÁRIOS CADASTRADOS     \n")
                      .append("================================\n");
              
               boolean temUser = false;
               while(rs.next()){
                   temUser = true;
                   msgUser.append("> NOME: ").append(rs.getString("nome")).append("\n")
                          .append("  |-- ID: ").append(rs.getInt("id_user")).append("\n")
                          .append("  |-- Cargo: ").append(rs.getString("cargo")).append("\n")
                          .append("--------------------------------\n");
               }
              
               rs.close();
               ps.close();
              
               if (temUser == true) {
                   visualizacao.exibirPainelScroll("Usuários do sistema", msgUser.toString(), 20, 34);
               } else {
                   JOptionPane.showMessageDialog(null, "Estoque vazio.");
               }
              	}
           }catch (SQLException e) {
           	JOptionPane.showMessageDialog(null, "Erro: mal funcionamento no banco de dados\nmensagem:" + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
           } catch (NumberFormatException e1) {
           	JOptionPane.showMessageDialog(null, "O id digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
           }
   }
  
   public static void atualizarUser(int id, String nome, String senha, String cargo, String objAtz) {
       if (post == null || !post.conC() || post.con == null) {
           JOptionPane.showMessageDialog(
               null,
               "Erro de conexão com o banco de dados.",
               "Erro",
               JOptionPane.ERROR_MESSAGE
           );
           return;
       }
       String campo = (objAtz != null) ? objAtz.trim().toLowerCase() : "";
       String atz = JOptionPane.showInputDialog("Digite o novo(a) " + objAtz + " do usuario:");
       if (atz == null) {
           return;
       }
       String valorLimpo = atz.trim();
       if (valorLimpo.isEmpty()) {
           JOptionPane.showMessageDialog(
               null,
               "O valor informado não pode estar vazio.",
               "Aviso",
               JOptionPane.WARNING_MESSAGE
           );
           return;
       }
       try {
           switch (campo) {
               case "nome": {
                   String sqlNome = "UPDATE usuario SET nome = ? WHERE id_user = ?";
                   try (PreparedStatement psNome = post.con.prepareStatement(sqlNome)) {
                       psNome.setString(1, valorLimpo);
                       psNome.setInt(2, id);
                       psNome.executeUpdate();
                   }
                   // Se o usuário tiver registro na tabela do cargo atual, mantém o nome sincronizado lá também
                   String cargoAtual = (cargo != null) ? cargo.trim().toLowerCase() : "";
                   String tabelaAtual = resolverTabelaCargo(cargoAtual);
                   if (tabelaAtual != null) {
                       String sqlNomeFunc = "UPDATE " + tabelaAtual + " SET nome = ? WHERE usuario = ?";
                       try (PreparedStatement psNomeFunc = post.con.prepareStatement(sqlNomeFunc)) {
                           psNomeFunc.setString(1, valorLimpo);
                           psNomeFunc.setInt(2, id);
                           psNomeFunc.executeUpdate();
                       }
                   }
                   JOptionPane.showMessageDialog(null, "Nome atualizado com sucesso!");
                   break;
               }
               case "senha": {
                   String hashNovaSenha = UsuarioService.gerarHashSenha(atz);
                   String sqlSenha = "UPDATE usuario SET senha = ? WHERE id_user = ?";
                   try (PreparedStatement psSenha = post.con.prepareStatement(sqlSenha)) {
                       psSenha.setString(1, hashNovaSenha);
                       psSenha.setInt(2, id);
                       psSenha.executeUpdate();
                   }
                   JOptionPane.showMessageDialog(null, "Senha atualizada com sucesso!");
                   break;
               }
               case "cargo": {
                   String cargoAntigo = buscarCargoUsuario(id);
                   String novoCargo = valorLimpo.toLowerCase();
                   String tabelaAntiga = resolverTabelaCargo(cargoAntigo);
                   String tabelaNova = resolverTabelaCargo(novoCargo);
                   String colunaIdNova = resolverColunaIdCargo(novoCargo);
                   if (tabelaAntiga == null || tabelaNova == null || colunaIdNova == null) {
                       JOptionPane.showMessageDialog(
                           null,
                           "Cargo inválido! Use: vendedor, estoquista, financeiro ou gestor.",
                           "Aviso",
                           JOptionPane.WARNING_MESSAGE
                       );
                       return;
                   }
                   if (tabelaAntiga.equals(tabelaNova)) {
                       JOptionPane.showMessageDialog(
                           null,
                           "O usuário já possui o cargo \"" + novoCargo + "\".",
                           "Aviso",
                           JOptionPane.INFORMATION_MESSAGE
                       );
                       return;
                   }
                   String nomeAtual = (nome != null && !nome.trim().isEmpty())
                           ? nome.trim()
                           : buscarNomeUsuario(id);
                   if (nomeAtual == null || nomeAtual.isEmpty()) {
                       JOptionPane.showMessageDialog(
                           null,
                           "Não foi possível localizar o nome do usuário.",
                           "Erro",
                           JOptionPane.ERROR_MESSAGE
                       );
                       return;
                   }
                   post.con.setAutoCommit(false);
                   try {
                       // 1. Remove o registro da tabela do cargo anterior
                       String sqlDelete = "DELETE FROM " + tabelaAntiga + " WHERE usuario = ?";
                       try (PreparedStatement psDel = post.con.prepareStatement(sqlDelete)) {
                           psDel.setInt(1, id);
                           psDel.executeUpdate();
                       }
                       // 2. Atualiza o cargo na tabela usuario
                       String sqlUpdUser = "UPDATE usuario SET cargo = ? WHERE id_user = ?";
                       try (PreparedStatement psUpd = post.con.prepareStatement(sqlUpdUser)) {
                           psUpd.setString(1, novoCargo);
                           psUpd.setInt(2, id);
                           psUpd.executeUpdate();
                       }
                       // 3. Gera novo ID via função SQL e insere na tabela do novo cargo
                       int novoIdFunc = gerarIdCargoNoBanco(novoCargo);
                       String sqlInsert = "INSERT INTO " + tabelaNova + " (" + colunaIdNova + ", usuario, nome) VALUES (?, ?, ?)";
                       try (PreparedStatement psIns = post.con.prepareStatement(sqlInsert)) {
                           psIns.setInt(1, novoIdFunc);
                           psIns.setInt(2, id);
                           psIns.setString(3, nomeAtual);
                           psIns.executeUpdate();
                       }
                       post.con.commit();
                       JOptionPane.showMessageDialog(
                           null,
                           "Cargo atualizado para \"" + novoCargo + "\" com sucesso! Novo ID (" + colunaIdNova + "): " + novoIdFunc
                       );
                   } catch (SQLException ex) {
                       post.con.rollback();
                       throw ex;
                   } finally {
                       post.con.setAutoCommit(true);
                   }
                   break;
               }
               default:
                   JOptionPane.showMessageDialog(
                       null,
                       "Campo de atualização inválido: " + objAtz,
                       "Aviso",
                       JOptionPane.WARNING_MESSAGE
                   );
                   break;
           }
       } catch (SQLException e) {
           JOptionPane.showMessageDialog(
               null,
               "Erro: mal funcionamento no banco de dados\nmensagem: " + e.getMessage(),
               "Erro SQL",
               JOptionPane.ERROR_MESSAGE
           );
       }
   }
  
   private static String buscarCargoUsuario(int idUser) throws SQLException {
       String sql = "SELECT cargo FROM usuario WHERE id_user = ?";
       try (PreparedStatement ps = post.con.prepareStatement(sql)) {
           ps.setInt(1, idUser);
           try (ResultSet rs = ps.executeQuery()) {
               if (rs.next()) {
                   String cargoBanco = rs.getString("cargo");
                   return (cargoBanco != null) ? cargoBanco.trim().toLowerCase() : null;
               }
               return null;
           }
       }
   }
   private static String resolverTabelaCargo(String cargo) {
       if (cargo == null) return null;
       switch (cargo.trim().toLowerCase()) {
           case "vendedor":
               return "vendedor";
           case "estoquista":
               return "estoquista";
           case "financeiro":
               return "financeiro";
           case "gestor":
               return "gestor";
           default:
               return null;
       }
   }
   private static String resolverColunaIdCargo(String cargo) {
       if (cargo == null) return null;
       switch (cargo.trim().toLowerCase()) {
           case "vendedor":
               return "id_vendedor";
           case "estoquista":
               return "id_estoquista";
           case "financeiro":
               return "id_financeiro";
           case "gestor":
               return "id_gestor";
           default:
               return null;
       }
   }
   private static String buscarNomeUsuario(int idUser) throws SQLException {
       String sql = "SELECT nome FROM usuario WHERE id_user = ?";
       try (PreparedStatement ps = post.con.prepareStatement(sql)) {
           ps.setInt(1, idUser);
           try (ResultSet rs = ps.executeQuery()) {
               return rs.next() ? rs.getString("nome") : null;
           }
       }
   }
   private static int gerarIdCargoNoBanco(String cargo) throws SQLException {
       String sql = "SELECT public.id_randomico(?)";
       try (PreparedStatement ps = post.con.prepareStatement(sql)) {
           ps.setString(1, cargo);
           try (ResultSet rs = ps.executeQuery()) {
               if (rs.next()) {
                   return rs.getInt(1);
               }
           }
       }
       throw new SQLException("Falha ao obter ID gerado para o cargo: " + cargo);
   }
  
   public static void deletarUser(int id, String nome, String senha, String cargo) {
       try {
           if (post.conC()) {
           	String sqlDelete = "";
               switch(cargo) {
                   case "vendedor":
                       sqlDelete = "DELETE FROM vendedor WHERE usuario = ?";
                       break;
                   case "estoquista":
                       sqlDelete = "DELETE FROM estoquista WHERE usuario = ?";
                       break;
                   case "financeiro":
                       sqlDelete = "DELETE FROM financeiro WHERE usuario = ?";
                       break;
                   case "gestor":
                       sqlDelete = "DELETE FROM gestor WHERE usuario = ?";
                       break;
               }
               ps = post.con.prepareStatement(sqlDelete);
               ps.setInt(1, id);
               ps.execute();
               ps.close();
              
               ps1 = post.con.prepareStatement("DELETE FROM usuario WHERE id_user = ?");
               ps1.setInt(1, id);
               ps1.execute();
               ps1.close();
              
               JOptionPane.showMessageDialog(null, "Usuário deletado do sistema!\nID: " + id);
              	}
           }catch (SQLException e) {
           	JOptionPane.showMessageDialog(null, "Erro: mal funcionamento no banco de dados\nmensagem:" + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
           } catch (NumberFormatException e1) {
           	JOptionPane.showMessageDialog(null, "O id digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
           }
   }
 }
