package service;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.CallableStatement;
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

public class EstoqueService {
	static Banco post = new Banco();
    static UsuarioService userPrt = new UsuarioService();
    static Visualizacao visualizacao = new Visualizacao();
    static PreparedStatement ps;
    static ResultSet rs;
    static int utilizaRand;
    
    public static double calcularProd(double id) {
        return calcularProd((int) id, "ROTATIVO");
    }

    public static double calcularProd(int id, String tipoProduto) {
        double preco = 0.0;
        if (post == null || !post.conC() || post.con == null) {
            return preco;
        }

        String tipoNormalizado = (tipoProduto != null) ? tipoProduto.trim().toUpperCase() : "ROTATIVO";
        String sql = "FISICO".equals(tipoNormalizado)
            ? "SELECT preco FROM public.produto_fixo WHERE id_insumo = ?"
            : "SELECT preco FROM public.produto_rotativo WHERE id_estoque = ?";

        try (PreparedStatement psLocal = post.con.prepareStatement(sql)) {
            psLocal.setInt(1, id);
            try (ResultSet rsLocal = psLocal.executeQuery()) {
                if (rsLocal.next()) {
                    preco = rsLocal.getDouble("preco");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                null,
                "Erro: mal funcionamento no banco de dados\n" + e.getMessage(),
                "Erro SQL",
                JOptionPane.ERROR_MESSAGE
            );
        }

        return preco;
    }
    
    public static void inserirEstoque(int id, String nome, int qtd_fisica, String tipo, String tamanho, String marca, String encaixe, double preco, double volume) {
    	try {
	    	if (post.conC()) {
	    			utilizaRand = userPrt.gerarId("produto_rotativo");
			        ps = post.con.prepareStatement("INSERT INTO produto_rotativo(id_estoque, nome_prod, quantidade, tipo_prod, tamanho, marca, encaixe, preco, volume_p_caixa) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)");
			        ps.setInt(1, utilizaRand);
			        ps.setString(2, nome);
			        ps.setInt(3, qtd_fisica);
			        ps.setString(4, tipo);
			        ps.setString(5, tamanho);
			        ps.setString(6, marca);
			        ps.setString(7, encaixe);
			        ps.setDouble(8, preco);
			        ps.setDouble(9, volume);
			        ps.execute();
			        JOptionPane.showMessageDialog(null, "Produto adicionado ao estoque!\nCodigo ID gerado: " + utilizaRand);
			        ps.close();
	    	}
    	}catch (SQLException e) {
    		JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e1) {
        	JOptionPane.showMessageDialog(null, "O id digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void selecionarEstoque(int id, String nome, int qtd_fisica, String tipo, String tamanho, String marca, String encaixe, double preco, double volume) {
    	try {
    		StringBuilder msgEstoque = new StringBuilder();
            if (post.conC()) {
            	String sql = "SELECT * FROM produto_rotativo ORDER BY nome_prod ASC";
                ps = post.con.prepareStatement(sql);
                rs = ps.executeQuery();
                
                msgEstoque.append("================================\n")
                          .append("       CONTROLE DE ESTOQUE     \n")
                          .append("================================\n\n");
                
                boolean temDados = false;
                while (rs.next()) {
                    temDados = true;
                    msgEstoque.append("> PRODUTO: ").append(rs.getString("nome_prod").toUpperCase()).append("\n")
                              .append("  |-- ID: ").append(rs.getInt("id_estoque")).append("\n")
                              .append("  |-- Qtd Fisica: ").append(rs.getInt("quantidade")).append(" un\n")
                              .append("  |-- Volume p/caixa: ").append(rs.getInt("volume_p_caixa")).append(" m^2\n")
                              .append("  |-- Tipo: ").append(rs.getString("tipo_prod")).append("\n")
                              .append(" | Tam: ").append(rs.getString("tamanho")).append("\n")
                              .append("  |-- Marca: ").append(rs.getString("marca")).append(" | Encaixe: ").append(rs.getString("encaixe")).append("\n")
                              .append(String.format("  |-- Preco: R$ %.2f\n", rs.getDouble("preco")))
                              .append("--------------------------------\n");
                }
                rs.close();
                ps.close();
                
                if (temDados) {
                    visualizacao.exibirPainelScroll("Estoque Rotativo", msgEstoque.toString(), 20, 34);
                } else {
                    JOptionPane.showMessageDialog(null, "Estoque vazio.");
                }
            }
    	}catch (SQLException e) {
    		JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e1) {
        	JOptionPane.showMessageDialog(null, "O id digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void procurarEstoque(int id, String nome, int qtd_fisica, String tipo, String tamanho, String marca, String encaixe, double preco, double volume) {
    	try { 
    		StringBuilder msgEstoque = new StringBuilder();
            if (post.conC()) {
            	String sqlEsp = "SELECT * FROM produto_rotativo WHERE nome_prod LIKE ?";
                ps = post.con.prepareStatement(sqlEsp);
                ps.setString(1, "%" + nome + "%");
                rs = ps.executeQuery();
                
                msgEstoque.append("================================\n")
                          .append("       RESULTADO DA BUSCA DE ESTOQUE    \n")
                          .append("================================\n\n");
                
                boolean achou = false;
                while(rs.next()){
                    achou = true;
                    msgEstoque.append("> PRODUTO: ").append(rs.getString("nome_prod").toUpperCase()).append("\n")
                              .append("  |-- ID: ").append(rs.getInt("id_estoque")).append("\n")
                              .append("  |-- Qtd: ").append(rs.getInt("quantidade")).append(" un\n")
                              .append("  |-- Volume p/caixa: ").append(rs.getInt("volume_p_caixa")).append(" m^2\n")
                              .append("  |-- Tipo: ").append(rs.getString("tipo_prod")).append("\n")
                              .append(" | Tam: ").append(rs.getString("tamanho")).append("\n")
                              .append(String.format("  |-- Preco: R$ %.2f\n", rs.getDouble("preco")))
                              .append("--------------------------------\n");
                }
                rs.close();
                ps.close();
                
                if(achou) {
                    visualizacao.exibirPainelScroll("Busca de Estoque", msgEstoque.toString(), 78, 57);
                } else {
                    JOptionPane.showMessageDialog(null, "Nenhum produto correspondente localizado.");
                }
            }
    	}catch (SQLException e) {
    		JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e1) {
        	JOptionPane.showMessageDialog(null, "O id digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void atualizarEstoque(String objAtz, int id, String nome, int qtd_fisica, String tipo, String tamanho, String marca, String encaixe, double preco, double volume) {
    	try {
            if (post.conC()) {
            	String sqlUpdate = "UPDATE produto_rotativo SET ";
            	String script = " WHERE id_estoque ="+id+"";
            	String dialog;
            	int dialog1;
            	double dialog2;
            	if(objAtz.equals("nome")) {
            		dialog = JOptionPane.showInputDialog(null, "Digite o novo nome do produto:");
            		ps = post.con.prepareStatement(sqlUpdate + "nome_prod = ?" +  script);
            		ps.setString(1, dialog);
            		}else if(objAtz.equals("quantidade")) {
            		dialog1 = Integer.parseInt(JOptionPane.showInputDialog(null, "Digite a nova quantidade do produto:"));
            		ps = post.con.prepareStatement(sqlUpdate + ""+ objAtz +" = " + dialog1 + script);
            	}else if(objAtz.equals("tipo")) {
            		String[] tipos = {"piso laminado","piso vinilico", "piso floorest", "persiana", "rodapé"};
					tipo = (String) JOptionPane.showInputDialog(null, "escolha o tipo de produto", "Tipos", JOptionPane.INFORMATION_MESSAGE, null, tipos, tipos[0]);
            		ps = post.con.prepareStatement(sqlUpdate + "tipo = ?" +  script);
            		ps.setString(1, tipo);
            	}else if(objAtz.equals("tamanho")) {
            		dialog = JOptionPane.showInputDialog(null, "Digite o novo tamanho do produto(Largura x Altura x Peças por caixa):");
            		ps = post.con.prepareStatement(sqlUpdate + ""+ objAtz +" = ?" +  script);
            		ps.setString(1, dialog);
            	}else if(objAtz.equals("marca")) {
            		dialog = JOptionPane.showInputDialog(null, "Digite o nova marca do produto:");
            		ps = post.con.prepareStatement(sqlUpdate + ""+ objAtz +" = ?" +  script);
            		ps.setString(1, dialog);
            	}else if(objAtz.equals("encaixe")) {
            		dialog = JOptionPane.showInputDialog(null, "Digite o novo encaixe do produto:");
            		ps = post.con.prepareStatement(sqlUpdate + ""+ objAtz +" = ?" +  script);
            		ps.setString(1, dialog);
            	}else if(objAtz.equals("preco")){
            		dialog2 = Double.parseDouble(JOptionPane.showInputDialog(null, "Digite o novo preco do produto:"));
            		ps = post.con.prepareStatement(sqlUpdate + ""+ objAtz +" = ?" +  script);
            		ps.setDouble(1, dialog2);
            	}
            	ps.execute();
            	ps.close();
            }
    	}catch (SQLException e) {
    		JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e1) {
        	JOptionPane.showMessageDialog(null, "O id digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void deletarEstoque(int id, String nome, int qtd_fisica, String tipo, String tamanho, String marca, String encaixe, double preco, double volume) {
    	try {
            if (post.conC()) {
            	ps = post.con.prepareStatement("DELETE from produto_rotativo WHERE id_estoque =" +id+"");
            	ps.execute();
            	ps.close();
            	JOptionPane.showMessageDialog(null, "Produto deletado de id " +id+ " deletado com sucesso!");
            }
    	}catch (SQLException e) {
    		JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e1) {
        	JOptionPane.showMessageDialog(null, "O id digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    //métodos para a tabela produto_fixo
    public static void inserirEstoqueFixo(
            int idInsumo,
            String nomeInsumo,
            int quantidade,
            String categoriaMaterial,
            String tamanho,
            String unidadeMedida,
            String marca,
            String aplicacaoSuperficie,
            String rendimentoAprox,
            double preco,
            double volumePorCaixa) {
        try {
            if (post != null && post.conC() && post.con != null) {
                int novoId = userPrt.gerarId("produto_fixo");
                String sql = "INSERT INTO public.produto_fixo(" +
                             "id_insumo, nome_insumo, quantidade, categoria_material, " +
                             "tamanho, unidade_medida, marca, aplicacao_superficie, " +
                             "rendimento_aprox, preco, volume_p_caixa) " +
                             "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

                try (PreparedStatement psFixo = post.con.prepareStatement(sql)) {
                    psFixo.setInt(1, novoId);
                    psFixo.setString(2, nomeInsumo);
                    psFixo.setInt(3, quantidade);
                    psFixo.setString(4, categoriaMaterial);
                    psFixo.setString(5, tamanho);
                    psFixo.setString(6, unidadeMedida);
                    psFixo.setString(7, marca);
                    psFixo.setString(8, aplicacaoSuperficie);
                    psFixo.setString(9, rendimentoAprox);
                    psFixo.setDouble(10, preco);
                    psFixo.setDouble(11, volumePorCaixa);
                    psFixo.executeUpdate();
                }

                JOptionPane.showMessageDialog(null, "Insumo físico adicionado ao estoque!\nCódigo ID gerado: " + novoId);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados\n" + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e1) {
            JOptionPane.showMessageDialog(null, "O ID digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void selecionarEstoqueFixo() {
        try {
            if (post != null && post.conC() && post.con != null) {
                String sql = "SELECT id_insumo, nome_insumo, quantidade, categoria_material, " +
                             "tamanho, unidade_medida, marca, aplicacao_superficie, " +
                             "rendimento_aprox, preco, volume_p_caixa " +
                             "FROM public.produto_fixo ORDER BY nome_insumo ASC";

                StringBuilder msgEstoque = new StringBuilder();
                msgEstoque.append("================================\n")
                          .append("     ESTOQUE FÍSICO (INSUMOS)    \n")
                          .append("================================\n\n");

                boolean temDados = false;
                try (PreparedStatement psFixo = post.con.prepareStatement(sql);
                     ResultSet rsFixo = psFixo.executeQuery()) {

                    while (rsFixo.next()) {
                        temDados = true;
                        msgEstoque.append("> INSUMO: ").append(rsFixo.getString("nome_insumo").toUpperCase()).append("\n")
                                  .append("  |-- ID: ").append(rsFixo.getInt("id_insumo")).append("\n")
                                  .append("  |-- Quantidade: ").append(rsFixo.getInt("quantidade"))
                                  .append(" ").append(rsFixo.getString("unidade_medida")).append("\n")
                                  .append("  |-- Categoria: ").append(rsFixo.getString("categoria_material")).append("\n")
                                  .append("  |-- Tamanho: ").append(rsFixo.getString("tamanho")).append("\n")
                                  .append("  |-- Marca: ").append(rsFixo.getString("marca")).append("\n")
                                  .append("  |-- Aplicação: ").append(rsFixo.getString("aplicacao_superficie")).append("\n")
                                  .append("  |-- Rendimento: ").append(rsFixo.getString("rendimento_aprox")).append("\n")
                                  .append("  |-- Volume p/ caixa: ").append(rsFixo.getDouble("volume_p_caixa")).append("\n")
                                  .append(String.format("  |-- Preço: R$ %.2f\n", rsFixo.getDouble("preco")))
                                  .append("--------------------------------\n");
                    }
                }

                if (temDados) {
                    visualizacao.exibirPainelScroll("Estoque Físico", msgEstoque.toString(), 20, 34);
                } else {
                    JOptionPane.showMessageDialog(null, "Estoque físico vazio.");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados\n" + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void procurarEstoqueFixo(String termoBusca) {
        try {
            if (post != null && post.conC() && post.con != null) {
                String filtro = (termoBusca != null) ? termoBusca.trim() : "";

                String sqlEsp = "SELECT id_insumo, nome_insumo, quantidade, categoria_material, " +
                                "tamanho, unidade_medida, marca, aplicacao_superficie, " +
                                "rendimento_aprox, preco, volume_p_caixa " +
                                "FROM public.produto_fixo " +
                                "WHERE nome_insumo ILIKE ? OR categoria_material ILIKE ? OR aplicacao_superficie ILIKE ? " +
                                "ORDER BY nome_insumo ASC";

                StringBuilder msgEstoque = new StringBuilder();
                msgEstoque.append("================================\n")
                          .append("  RESULTADO DA BUSCA (ESTOQUE FÍSICO) \n")
                          .append("================================\n\n");

                boolean achou = false;
                try (PreparedStatement psFixo = post.con.prepareStatement(sqlEsp)) {
                    String padrao = "%" + filtro + "%";
                    psFixo.setString(1, padrao);
                    psFixo.setString(2, padrao);
                    psFixo.setString(3, padrao);

                    try (ResultSet rsFixo = psFixo.executeQuery()) {
                        while (rsFixo.next()) {
                            achou = true;
                            msgEstoque.append("> INSUMO: ").append(rsFixo.getString("nome_insumo").toUpperCase()).append("\n")
                                      .append("  |-- ID: ").append(rsFixo.getInt("id_insumo")).append("\n")
                                      .append("  |-- Quantidade: ").append(rsFixo.getInt("quantidade"))
                                      .append(" ").append(rsFixo.getString("unidade_medida")).append("\n")
                                      .append("  |-- Categoria: ").append(rsFixo.getString("categoria_material")).append("\n")
                                      .append("  |-- Tamanho: ").append(rsFixo.getString("tamanho")).append("\n")
                                      .append("  |-- Marca: ").append(rsFixo.getString("marca")).append("\n")
                                      .append("  |-- Aplicação: ").append(rsFixo.getString("aplicacao_superficie")).append("\n")
                                      .append("  |-- Rendimento: ").append(rsFixo.getString("rendimento_aprox")).append("\n")
                                      .append("  |-- Volume p/ caixa: ").append(rsFixo.getDouble("volume_p_caixa")).append("\n")
                                      .append(String.format("  |-- Preço: R$ %.2f\n", rsFixo.getDouble("preco")))
                                      .append("--------------------------------\n");
                        }
                    }
                }

                if (achou) {
                    visualizacao.exibirPainelScroll("Busca de Estoque Físico", msgEstoque.toString(), 78, 57);
                } else {
                    JOptionPane.showMessageDialog(null, "Nenhum insumo físico correspondente localizado.");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados\n" + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void atualizarEstoqueFixo(String objAtz, int idInsumo) {
        try {
            if (post != null && post.conC() && post.con != null) {
                String sqlUpdate = null;

                switch (objAtz) {
                    case "nome":
                        String novoNome = JOptionPane.showInputDialog(null, "Digite o novo nome do insumo:");
                        if (novoNome == null) return;
                        sqlUpdate = "UPDATE public.produto_fixo SET nome_insumo = ? WHERE id_insumo = ?";
                        try (PreparedStatement psFixo = post.con.prepareStatement(sqlUpdate)) {
                            psFixo.setString(1, novoNome.trim());
                            psFixo.setInt(2, idInsumo);
                            psFixo.executeUpdate();
                        }
                        break;

                    case "quantidade":
                        String qtdStr = JOptionPane.showInputDialog(null, "Digite a nova quantidade do insumo:");
                        if (qtdStr == null) return;
                        int novaQtd = Integer.parseInt(qtdStr.trim());
                        sqlUpdate = "UPDATE public.produto_fixo SET quantidade = ? WHERE id_insumo = ?";
                        try (PreparedStatement psFixo = post.con.prepareStatement(sqlUpdate)) {
                            psFixo.setInt(1, novaQtd);
                            psFixo.setInt(2, idInsumo);
                            psFixo.executeUpdate();
                        }
                        break;

                    case "categoria":
                        String[] categorias = { "Manta", "Cola", "Silicone/Selante", "Bucha/Parafuso", "Espaçador", "Ferramenta" };
                        String novaCat = (String) JOptionPane.showInputDialog(
                            null, "Escolha a categoria do material:", "Categoria",
                            JOptionPane.INFORMATION_MESSAGE, null, categorias, categorias[0]
                        );
                        if (novaCat == null) return;
                        sqlUpdate = "UPDATE public.produto_fixo SET categoria_material = ? WHERE id_insumo = ?";
                        try (PreparedStatement psFixo = post.con.prepareStatement(sqlUpdate)) {
                            psFixo.setString(1, novaCat);
                            psFixo.setInt(2, idInsumo);
                            psFixo.executeUpdate();
                        }
                        break;

                    case "tamanho":
                        String novoTam = JOptionPane.showInputDialog(null, "Digite o novo tamanho/especificação:");
                        if (novoTam == null) return;
                        sqlUpdate = "UPDATE public.produto_fixo SET tamanho = ? WHERE id_insumo = ?";
                        try (PreparedStatement psFixo = post.con.prepareStatement(sqlUpdate)) {
                            psFixo.setString(1, novoTam.trim());
                            psFixo.setInt(2, idInsumo);
                            psFixo.executeUpdate();
                        }
                        break;

                    case "unidade":
                        String[] unidades = { "ROLO", "TUBO", "PACOTE", "UN", "METRO" };
                        String novaUn = (String) JOptionPane.showInputDialog(
                            null, "Escolha a unidade de medida:", "Unidade",
                            JOptionPane.INFORMATION_MESSAGE, null, unidades, unidades[0]
                        );
                        if (novaUn == null) return;
                        sqlUpdate = "UPDATE public.produto_fixo SET unidade_medida = ? WHERE id_insumo = ?";
                        try (PreparedStatement psFixo = post.con.prepareStatement(sqlUpdate)) {
                            psFixo.setString(1, novaUn);
                            psFixo.setInt(2, idInsumo);
                            psFixo.executeUpdate();
                        }
                        break;

                    case "marca":
                        String novaMarca = JOptionPane.showInputDialog(null, "Digite a nova marca do insumo:");
                        if (novaMarca == null) return;
                        sqlUpdate = "UPDATE public.produto_fixo SET marca = ? WHERE id_insumo = ?";
                        try (PreparedStatement psFixo = post.con.prepareStatement(sqlUpdate)) {
                            psFixo.setString(1, novaMarca.trim());
                            psFixo.setInt(2, idInsumo);
                            psFixo.executeUpdate();
                        }
                        break;

                    case "aplicacao":
                        String novaAplic = JOptionPane.showInputDialog(null, "Digite a nova aplicação/superfície:");
                        if (novaAplic == null) return;
                        sqlUpdate = "UPDATE public.produto_fixo SET aplicacao_superficie = ? WHERE id_insumo = ?";
                        try (PreparedStatement psFixo = post.con.prepareStatement(sqlUpdate)) {
                            psFixo.setString(1, novaAplic.trim());
                            psFixo.setInt(2, idInsumo);
                            psFixo.executeUpdate();
                        }
                        break;

                    case "rendimento":
                        String novoRend = JOptionPane.showInputDialog(null, "Digite o novo rendimento aproximado:");
                        if (novoRend == null) return;
                        sqlUpdate = "UPDATE public.produto_fixo SET rendimento_aprox = ? WHERE id_insumo = ?";
                        try (PreparedStatement psFixo = post.con.prepareStatement(sqlUpdate)) {
                            psFixo.setString(1, novoRend.trim());
                            psFixo.setInt(2, idInsumo);
                            psFixo.executeUpdate();
                        }
                        break;

                    case "preco":
                        String precoStr = JOptionPane.showInputDialog(null, "Digite o novo preço do insumo:");
                        if (precoStr == null) return;
                        double novoPreco = Double.parseDouble(precoStr.trim().replace(",", "."));
                        sqlUpdate = "UPDATE public.produto_fixo SET preco = ? WHERE id_insumo = ?";
                        try (PreparedStatement psFixo = post.con.prepareStatement(sqlUpdate)) {
                            psFixo.setDouble(1, novoPreco);
                            psFixo.setInt(2, idInsumo);
                            psFixo.executeUpdate();
                        }
                        break;

                    case "volume":
                        String volStr = JOptionPane.showInputDialog(null, "Digite o novo volume por caixa:");
                        if (volStr == null) return;
                        double novoVol = Double.parseDouble(volStr.trim().replace(",", "."));
                        sqlUpdate = "UPDATE public.produto_fixo SET volume_p_caixa = ? WHERE id_insumo = ?";
                        try (PreparedStatement psFixo = post.con.prepareStatement(sqlUpdate)) {
                            psFixo.setDouble(1, novoVol);
                            psFixo.setInt(2, idInsumo);
                            psFixo.executeUpdate();
                        }
                        break;

                    default:
                        return;
                }

                JOptionPane.showMessageDialog(null, "Insumo físico atualizado com sucesso!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados\n" + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e1) {
            JOptionPane.showMessageDialog(null, "Digite um número válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void deletarEstoqueFixo(int idInsumo) {
        try {
            if (post != null && post.conC() && post.con != null) {
                String sql = "DELETE FROM public.produto_fixo WHERE id_insumo = ?";
                try (PreparedStatement psFixo = post.con.prepareStatement(sql)) {
                    psFixo.setInt(1, idInsumo);
                    psFixo.executeUpdate();
                }
                JOptionPane.showMessageDialog(null, "Insumo físico de ID " + idInsumo + " deletado com sucesso!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados\n" + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e1) {
            JOptionPane.showMessageDialog(null, "O ID digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    //métodos para o procedure upt_estoque()
    public static void darBaixa() {
        try {
            if (post != null && post.conC() && post.con != null) {
                String sql = "SELECT id_item, quantidade, preco_unitario, estoque, pedido, tipo_produto " +
                             "FROM public.item_pedido ORDER BY id_item ASC";

                StringBuilder msgAgend = new StringBuilder();
                msgAgend.append("===============================\n")
                        .append("      Situacao dos pedidos     \n")
                        .append("===============================\n");

                boolean dados = false;
                try (PreparedStatement psLocal = post.con.prepareStatement(sql);
                     ResultSet rsLocal = psLocal.executeQuery()) {

                    while (rsLocal.next()) {
                        dados = true;

                        String tipoProd = rsLocal.getString("tipo_produto");
                        if (tipoProd == null || tipoProd.trim().isEmpty()) {
                            tipoProd = "ROTATIVO";
                        }

                        msgAgend.append("> ID item PEDIDO: ").append(rsLocal.getInt("id_item")).append("\n")
                                .append(" |-- Tipo Produto: ").append(tipoProd).append("\n")
                                .append(" |-- Quantidade: ").append(rsLocal.getInt("quantidade")).append("\n")
                                .append(String.format(" |-- Preco unitario: R$ %.2f\n", rsLocal.getDouble("preco_unitario")))
                                .append(" |-- ID do Pedido: ").append(rsLocal.getInt("pedido")).append("\n")
                                .append(" |-- ID do Estoque: ").append(rsLocal.getInt("estoque")).append("\n")
                                .append("------------------------------\n");
                    }
                }

                if (dados) {
                    gerenciarBaixas("Gerenciar itens dos pedidos", msgAgend.toString(), 18, 32);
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
    
    public static void gerenciarBaixas(String titulo, String texto, int linhas, int colunas) {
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

        // 2. Campo de texto para o usuário digitar o ID do item
        JTextField txtIdPedido = new JTextField(10);

        // 3. Monta o painel principal
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel painelInput = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelInput.add(new JLabel("ID do Item:"));
        painelInput.add(txtIdPedido);
        panel.add(painelInput, BorderLayout.SOUTH);

        // 4. Opções de botões
        Object[] botoes = { "Dar baixa", "Cancelar" };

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

        String idDigitado = txtIdPedido.getText().trim();
        if (idDigitado.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Por favor, digite o ID do item.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idItemAlvo = Integer.parseInt(idDigitado);

            if (post == null || !post.conC() || post.con == null) {
                JOptionPane.showMessageDialog(null, "Erro de conexão com o banco de dados.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (escolha == 0) {
                int pedidoSel = 0;
                int idEstoqueItem = 0;
                int qtdItem = 0;
                double precoUnitarioItem = 0.0;
                String tipoProduto = "ROTATIVO";
                boolean itemEncontrado = false;

                String sqlItem = "SELECT pedido, estoque, quantidade, preco_unitario, tipo_produto FROM public.item_pedido WHERE id_item = ?";
                try (PreparedStatement psItem = post.con.prepareStatement(sqlItem)) {
                    psItem.setInt(1, idItemAlvo);
                    try (ResultSet rsItem = psItem.executeQuery()) {
                        if (rsItem.next()) {
                            itemEncontrado = true;
                            pedidoSel = rsItem.getInt("pedido");
                            idEstoqueItem = rsItem.getInt("estoque");
                            qtdItem = rsItem.getInt("quantidade");
                            precoUnitarioItem = rsItem.getDouble("preco_unitario");
                            String tipoBanco = rsItem.getString("tipo_produto");
                            if (tipoBanco != null && !tipoBanco.trim().isEmpty()) {
                                tipoProduto = tipoBanco.trim().toUpperCase();
                            }
                        }
                    }
                }

                if (!itemEncontrado) {
                    JOptionPane.showMessageDialog(null, "Item com ID " + idItemAlvo + " não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                boolean aprovacao = false;
                String tipoAtendimento = "entrega";
                String sqlPedido = "SELECT aprovacao, tipo_atendimento FROM public.pedido WHERE id_pedido = ?";
                try (PreparedStatement psPed = post.con.prepareStatement(sqlPedido)) {
                    psPed.setInt(1, pedidoSel);
                    try (ResultSet rsPed = psPed.executeQuery()) {
                        if (rsPed.next()) {
                            aprovacao = rsPed.getBoolean("aprovacao");
                            String atendBanco = rsPed.getString("tipo_atendimento");
                            if (atendBanco != null && !atendBanco.trim().isEmpty()) {
                                tipoAtendimento = atendBanco.trim().toLowerCase();
                            }
                        }
                    }
                }
                String statusAgend = "";
                String sqlAgend = "SELECT status_cor FROM agendamento WHERE pedido = ?";
                try (PreparedStatement psAg = post.con.prepareStatement(sqlAgend)) {
                    psAg.setInt(1, pedidoSel);
                    try (ResultSet rsAg = psAg.executeQuery()) {
                        if (rsAg.next()) {
                            statusAgend = rsAg.getString("status_cor");
                        }
                    }
                }

                boolean agendamentoOk = !"instalacao".equals(tipoAtendimento) || "Concluido".equalsIgnoreCase(statusAgend);
                java.math.BigDecimal valorBaixa = java.math.BigDecimal.valueOf(qtdItem * precoUnitarioItem);
                if (aprovacao && agendamentoOk) {
                    if ("FISICO".equals(tipoProduto)) {
                    	 String sqlProc = "CALL upt_estoque(?, ?, ?, ?)";
                         try (CallableStatement csProc = post.con.prepareCall(sqlProc)) {
                         	csProc.setString(1, "fixo");
                             csProc.setInt(2, idEstoqueItem);
                             csProc.setInt(3, qtdItem);
                             csProc.setBigDecimal(4, valorBaixa);
                             csProc.execute();
                         }
                    } else {
                        String sqlProc = "CALL upt_estoque(?, ?, ?, ?)";
                        try (CallableStatement csProc = post.con.prepareCall(sqlProc)) {
                        	csProc.setString(1, "rotativo");
                            csProc.setInt(2, idEstoqueItem);
                            csProc.setInt(3, qtdItem);
                            csProc.setBigDecimal(4, valorBaixa);
                            csProc.execute();
                        }
                    }
                    JOptionPane.showMessageDialog(
                        null,
                        "Baixa do item " + idItemAlvo + " (" + tipoProduto + " | Pedido #" + pedidoSel + ") realizada com sucesso!"
                    );
                } else {
                    JOptionPane.showMessageDialog(
                        null,
                        "Não foi possível dar baixa.\n" +
                        "Atendimento: " + tipoAtendimento + "\n" +
                        "Aprovação do pedido: " + (aprovacao ? "aprovado" : "Nao aprovado") + "\n" +
                        "Status do agendamento: " + (statusAgend == null || statusAgend.isEmpty() ? "Não encontrado" : statusAgend),
                        "Condição não atendida",
                        JOptionPane.WARNING_MESSAGE
                    );
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "O ID digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e1) {
            JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados\n" + e1.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

}
