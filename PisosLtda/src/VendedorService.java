package service;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Random;
import javax.swing.JOptionPane;
import connection.Banco;
public class VendedorService {
	static Banco post = new Banco();
    static PreparedStatement ps;
    static ResultSet rs;
    static Random rd = new Random();
    static int utilizaRand;
    static Visualizacao visualizacao = new Visualizacao();
    static UsuarioService userPrt = new UsuarioService();
    static String sql;
    
//vendedor
	public static void inserirCliente(int id_cliente, String nome, String end, String tel) {
		try {
            if (post.conC()) {
            	sql = "INSERT INTO cliente(id_cliente, nome, endereco, telefone) VALUES(?, ?, ?, ?)";
                ps = post.con.prepareStatement(sql);
                ps.setInt(1, id_cliente);
                ps.setString(2, nome);
                ps.setString(3, end);
                ps.setString(4, tel);
                ps.execute();
                ps.close();
            }
		}catch(SQLException e) {
			JOptionPane.showMessageDialog(null, "Erro: mal funcionamento no banco de dados\nmensagem:" + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
        	}	
	}
	
	public static void inserirInst(int idStr, String data, String horario, String cor_status,
            int fk_pedido, int fk_cliente, String fk_instalador, String fk_entregador) {
try {
if (post != null && post.con != null && post.conC()) {
boolean aprovacao = false;
sql = "SELECT aprovacao FROM pedido WHERE id_pedido = ?";
try (PreparedStatement psPed = post.con.prepareStatement(sql)) {
psPed.setInt(1, fk_pedido);
try (ResultSet rsPed = psPed.executeQuery()) {
 if (rsPed.next()) {
     aprovacao = rsPed.getBoolean("aprovacao");
 }
}
}

if (!aprovacao) {
JOptionPane.showMessageDialog(null, "Pedido nao foi aprovado!");
return;
}

utilizaRand = userPrt.gerarId("agendamento");
String sqlIns = "INSERT INTO agendamento(id_agendamento, data_instalacao, hora, status_cor, pedido, cliente, instalador, entregador) "
       + "VALUES(?, ?, ?, ?, ?, ?, ?, ?)";

try (PreparedStatement psIns = post.con.prepareStatement(sqlIns)) {
psIns.setInt(1, utilizaRand);
psIns.setString(2, data);
psIns.setString(3, horario);
psIns.setString(4, cor_status);
psIns.setInt(5, fk_pedido);
psIns.setInt(6, fk_cliente);

if (fk_instalador == null || fk_instalador.trim().isEmpty()) {
 psIns.setNull(7, java.sql.Types.VARCHAR);
} else {
 psIns.setString(7, fk_instalador.trim());
}

if (fk_entregador == null || fk_entregador.trim().isEmpty()) {
 psIns.setNull(8, java.sql.Types.VARCHAR);
} else {
 psIns.setString(8, fk_entregador.trim());
}

psIns.executeUpdate();
}

// Só marca o entregador como indisponível DEPOIS que o agendamento foi inserido
if (fk_entregador != null && !fk_entregador.trim().isEmpty()) {
String sqlEnt = "UPDATE public.entregadores SET disponibilidade = false WHERE nome = ?";
try (PreparedStatement psEnt = post.con.prepareStatement(sqlEnt)) {
 psEnt.setString(1, fk_entregador.trim());
 psEnt.executeUpdate();
}

if (!existeEntregadorDisponivel()) {
 JOptionPane.showMessageDialog(null, "Atenção: não há mais entregadores disponíveis agora.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
}
}

// Se também houver instalador informado, marca como indisponível agora
if (fk_instalador != null && !fk_instalador.trim().isEmpty()) {
String sqlInst = "UPDATE public.instalador SET disponibilidade = false WHERE nome = ?";
try (PreparedStatement psInst = post.con.prepareStatement(sqlInst)) {
 psInst.setString(1, fk_instalador.trim());
 psInst.executeUpdate();
}
}

JOptionPane.showMessageDialog(null, "Agendamento concluído com sucesso!");
}
} catch (SQLException e) {
JOptionPane.showMessageDialog(
null,
"Erro: mal funcionamento no banco de dados\nmensagem:" ,
"Erro SQL",
JOptionPane.ERROR_MESSAGE
);
}
}
	
	private static boolean existeEntregadorDisponivel() {
        if (post == null || !post.conC() || post.con == null) {
            return false;
        }
        String sql = "SELECT 1 FROM public.entregadores WHERE disponibilidade = true LIMIT 1";
        try (PreparedStatement ps = post.con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        } catch (SQLException e) {
            return false;
        }
    }
	
	public static void selecionarInst(int idStr, String data, String horario, String cor_status, int fk_pedido, int fk_cliente) {
		try {
            if (post.conC()) {
            	String sql = "SELECT id_agendamento, data_instalacao, hora, status_cor, pedido, cliente FROM agendamento ORDER BY data_instalacao ASC";
                ps = post.con.prepareStatement(sql);
                rs = ps.executeQuery();
                
                StringBuilder msgAgend = new StringBuilder();
                msgAgend.append("============================\n")
                       .append("	CRONOGRAMA DE \n	INSTALACOES	\n")
                       .append("============================\n");
                
                boolean temDados = false;
                while (rs.next()) {
                    temDados = true;
                    msgAgend.append("> AGENDA ID: ").append(rs.getInt("id_agendamento")).append("\n")
                            .append("  |-- Data: ").append(rs.getString("data_instalacao")).append("\n")
                            .append("  |-- Horário: ").append(rs.getString("hora")).append("\n")
                            .append("  |-- Status: ").append(rs.getString("status_cor")).append("\n")
                            .append("  |-- Pedido Num: ").append(rs.getInt("pedido")).append("\n")
                            .append("  |-- Cliente ID: ").append(rs.getInt("cliente")).append("\n")
                            .append("------------------------------\n");
                }
                rs.close();
                ps.close();
                
                if (temDados) {
                	visualizacao.exibirPainelScroll("Agendamentos Localizados", msgAgend.toString(), 18, 32);
                } else {
                    JOptionPane.showMessageDialog(null, "Nenhum agendamento localizado.");
                }
            }
		}catch(SQLException e) {
			JOptionPane.showMessageDialog(null, "Erro: mal funcionamento no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
        	}	
	}
	
	// Sobrecarga mantendo a assinatura original de 7 parâmetros
	public static void atualizarInst(
	        String objAtz,
	        int idStr,
	        String data,
	        String horario,
	        String cor_status,
	        int fk_pedido,
	        int fk_cliente) {
	    atualizarInst(objAtz, idStr, data, horario, cor_status, fk_pedido, fk_cliente, "");
	}

	public static void atualizarInst(
	        String objAtz,
	        int idStr,
	        String data,
	        String horario,
	        String cor_status,
	        int fk_pedido,
	        int fk_cliente,
	        String novaDisponibilidade) {
	    try {
	        if (post == null || post.con == null || !post.conC()) {
	            JOptionPane.showMessageDialog(
	                null,
	                "Sem conexão ativa com o banco de dados.",
	                "Conexão",
	                JOptionPane.WARNING_MESSAGE
	            );
	            return;
	        }

	        String campo = (objAtz != null) ? objAtz.trim().toLowerCase() : "";

	        // 1. Atualização de disponibilidade de instalador ou entregador (coluna boolean)
	        if (campo.contains("disponibilidade") && (campo.contains("instalador") || campo.contains("entregador"))) {
	            boolean ehEntregador = campo.contains("entregador");
	            String tabelaAlvo = ehEntregador ? "public.entregadores" : "public.instalador";

	            String statusEscolhido = novaDisponibilidade;
	            if (statusEscolhido == null || statusEscolhido.trim().isEmpty()) {
	                String[] opcoesDisp = { "disponivel", "indisponivel" };
	                statusEscolhido = (String) JOptionPane.showInputDialog(
	                    null,
	                    "Escolha a disponibilidade do " + (ehEntregador ? "entregador" : "instalador") + ":",
	                    "Disponibilidade",
	                    JOptionPane.QUESTION_MESSAGE,
	                    null,
	                    opcoesDisp,
	                    opcoesDisp[0]
	                );
	                if (statusEscolhido == null) return;
	            }

	            String nomeAlvo = JOptionPane.showInputDialog(
	                null,
	                "Digite o nome do " + (ehEntregador ? "entregador" : "instalador") + ":"
	            );
	            if (nomeAlvo == null || nomeAlvo.trim().isEmpty()) return;

	            String normalizado = statusEscolhido.trim().toLowerCase();
	            boolean dispBoolean = normalizado.equals("disponivel")
	                || normalizado.equals("disponível")
	                || normalizado.equals("true")
	                || normalizado.equals("1");

	            String sqlDisp = ehEntregador
	                ? "UPDATE public.entregadores SET disponibilidade = ? WHERE LOWER(nome) = LOWER(?)"
	                : "UPDATE public.instalador SET disponibilidade = ?, qtd_instalacao = CASE WHEN ? = true THEN COALESCE(qtd_instalacao, 0) + 1 ELSE COALESCE(qtd_instalacao, 0) END WHERE LOWER(nome) = LOWER(?)";

	            int linhas;
	            try (PreparedStatement psDisp = post.con.prepareStatement(sqlDisp)) {
	                if (ehEntregador) {
	                    psDisp.setBoolean(1, dispBoolean);
	                    psDisp.setString(2, nomeAlvo.trim());
	                } else {
	                    psDisp.setBoolean(1, dispBoolean);
	                    psDisp.setBoolean(2, dispBoolean);
	                    psDisp.setString(3, nomeAlvo.trim());
	                }
	                linhas = psDisp.executeUpdate();
	            }

	            if (linhas > 0) {
	                JOptionPane.showMessageDialog(
	                    null,
	                    "Disponibilidade de " + nomeAlvo.trim() + " atualizada para "
	                        + (dispBoolean ? "Disponivel" : "Não Disponivel") + "!"
	                );
	            } else {
	                JOptionPane.showMessageDialog(
	                    null,
	                    "Nenhum registro encontrado com o nome '" + nomeAlvo.trim() + "'.",
	                    "Aviso",
	                    JOptionPane.WARNING_MESSAGE
	                );
	            }
	            return;
	        }

	        // 2. Finalização explícita do agendamento
	        if (campo.equals("finalizar") || campo.equals("finalizar agendamento")) {
	            String sqlStatus = "UPDATE public.agendamento SET status_cor = ? WHERE id_agendamento = ?";
	            int linhasAg;
	            try (PreparedStatement psStatus = post.con.prepareStatement(sqlStatus)) {
	                psStatus.setString(1, (cor_status != null && !cor_status.trim().isEmpty()) ? cor_status.trim() : "Instalado");
	                psStatus.setInt(2, idStr);
	                linhasAg = psStatus.executeUpdate();
	            }

	            if (linhasAg == 0) {
	                JOptionPane.showMessageDialog(
	                    null,
	                    "Nenhum agendamento encontrado com o ID " + idStr + ".",
	                    "Aviso",
	                    JOptionPane.WARNING_MESSAGE
	                );
	                return;
	            }

	            liberarResponsavelAgendamento(idStr);
	            JOptionPane.showMessageDialog(null, "Agendamento " + idStr + " finalizado com sucesso!");
	            return;
	        }

	        // 3. Atualização padrão de colunas da tabela agendamento
	        String colunaAgendamento;
	        String valorAgendamento;

	        switch (campo) {
	            case "data":
	                colunaAgendamento = "data";
	                valorAgendamento = data;
	                break;
	            case "hora":
	                colunaAgendamento = "hora";
	                valorAgendamento = horario;
	                break;
	            case "status_cor":
	                colunaAgendamento = "status_cor";
	                valorAgendamento = cor_status;
	                break;
	            default:
	                JOptionPane.showMessageDialog(
	                    null,
	                    "Opção de atualização não reconhecida: " + objAtz,
	                    "Aviso",
	                    JOptionPane.WARNING_MESSAGE
	                );
	                return;
	        }

	        String sqlAg = "UPDATE public.agendamento SET " + colunaAgendamento + " = ? WHERE id_agendamento = ?";
	        int linhasAtualizadas;
	        try (PreparedStatement psAg = post.con.prepareStatement(sqlAg)) {
	            psAg.setString(1, valorAgendamento);
	            psAg.setInt(2, idStr);
	            linhasAtualizadas = psAg.executeUpdate();
	        }

	        if (linhasAtualizadas == 0) {
	            JOptionPane.showMessageDialog(
	                null,
	                "Nenhum agendamento encontrado com o ID " + idStr + ".",
	                "Aviso",
	                JOptionPane.WARNING_MESSAGE
	            );
	            return;
	        }

	        // Se o status_cor foi marcado como finalizado/instalado, libera o responsável automaticamente
	        if ("status_cor".equals(colunaAgendamento) && valorAgendamento != null
	                && (valorAgendamento.equalsIgnoreCase("Instalado")
	                    || valorAgendamento.equalsIgnoreCase("Finalizado")
	                    || valorAgendamento.equalsIgnoreCase("Entregue"))) {
	            liberarResponsavelAgendamento(idStr);
	        }

	        JOptionPane.showMessageDialog(null, "atualização concluida!");
	    } catch (SQLException e) {
	        JOptionPane.showMessageDialog(
	            null,
	            "Erro: mal funcionamento no banco de dados\n" + e.getMessage(),
	            "Erro SQL",
	            JOptionPane.ERROR_MESSAGE
	        );
	    }
	}

	private static void liberarResponsavelAgendamento(int idAgendamento) throws SQLException {
	    String sqlBusca = "SELECT instalador, entregador FROM public.agendamento WHERE id_agendamento = ?";
	    try (PreparedStatement psBusca = post.con.prepareStatement(sqlBusca)) {
	        psBusca.setInt(1, idAgendamento);
	        try (ResultSet rs = psBusca.executeQuery()) {
	            if (rs.next()) {
	                String nomeInst = rs.getString("instalador");
	                String nomeEnt = rs.getString("entregador");

	                if (nomeEnt != null && !nomeEnt.trim().isEmpty()) {
	                    String sqlEnt = "UPDATE public.entregadores SET disponibilidade = true WHERE LOWER(nome) = LOWER(?)";
	                    try (PreparedStatement psEnt = post.con.prepareStatement(sqlEnt)) {
	                        psEnt.setString(1, nomeEnt.trim());
	                        psEnt.executeUpdate();
	                    }
	                }

	                if (nomeInst != null && !nomeInst.trim().isEmpty()) {
	                    String sqlInst = "UPDATE public.instalador SET disponibilidade = true, qtd_instalacao = COALESCE(qtd_instalacao, 0) + 1 WHERE LOWER(nome) = LOWER(?)";
	                    try (PreparedStatement psInst = post.con.prepareStatement(sqlInst)) {
	                        psInst.setString(1, nomeInst.trim());
	                        psInst.executeUpdate();
	                    }
	                }
	            }
	        }
	    }
	}
	
	public static void deletarInst(int idStr, String data, String horario, String cor_status, int fk_pedido, int fk_cliente) {
		try {
            if (post.conC()) {
            	 ps = post.con.prepareStatement("DELETE FROM agendamento WHERE id_agendamento = ?"); 
                 ps.setInt(1, idStr);
                 ps.execute();
                 ps.close();
                 JOptionPane.showMessageDialog(null, "Agendamento removido com sucesso!");
            }
		}catch(SQLException e) {
			JOptionPane.showMessageDialog(null, "Erro: mal funcionamento no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
        	}	catch(NumberFormatException e) {
			JOptionPane.showMessageDialog(null, "Erro: O Id deve conter apenas valores númericos válidos", "Erro", JOptionPane.ERROR_MESSAGE);
        	}	
	}
    
	public static void inserirPedido(
	        int idPedido,
	        int vendedor,
	        boolean aprovacao,
	        boolean statusPedido,
	        int cliente,
	        String dataPedido,
	        double valorTotal,
	        String nomeMaterial,
	        String idMaterial,
	        String qtdMateriais,
	        String tipoAtendimento,
	        String tiposProdutos) {
	    try {
	        if (post != null && post.conC() && post.con != null) {
	            // 1. nomematerial -> text[]
	            String[] arrayMateriais = (nomeMaterial != null && !nomeMaterial.trim().isEmpty())
	                ? java.util.Arrays.stream(nomeMaterial.split(","))
	                    .map(String::trim)
	                    .filter(s -> !s.isEmpty())
	                    .toArray(String[]::new)
	                : new String[0];

	            // 2. qtdmaterial -> integer[]
	            String[] partesQtds = (qtdMateriais != null && !qtdMateriais.trim().isEmpty())
	                ? java.util.Arrays.stream(qtdMateriais.split(","))
	                    .map(String::trim)
	                    .filter(s -> !s.isEmpty())
	                    .toArray(String[]::new)
	                : new String[0];

	            Integer[] arrayQtdsInt = new Integer[partesQtds.length];
	            for (int i = 0; i < partesQtds.length; i++) {
	                try {
	                    arrayQtdsInt[i] = Integer.parseInt(partesQtds[i]);
	                } catch (NumberFormatException e) {
	                    arrayQtdsInt[i] = 1;
	                }
	            }

	            // 3. idmaterial -> integer[]
	            String[] partesIds = (idMaterial != null && !idMaterial.trim().isEmpty())
	                ? java.util.Arrays.stream(idMaterial.split(","))
	                    .map(String::trim)
	                    .filter(s -> !s.isEmpty())
	                    .toArray(String[]::new)
	                : new String[0];

	            int tamanhoIds = Math.max(arrayMateriais.length, partesIds.length);
	            Integer[] arrayIdsMateriaisInt = new Integer[tamanhoIds];
	            for (int i = 0; i < tamanhoIds; i++) {
	                if (i < partesIds.length) {
	                    try {
	                        arrayIdsMateriaisInt[i] = Integer.parseInt(partesIds[i]);
	                    } catch (NumberFormatException e) {
	                        arrayIdsMateriaisInt[i] = userPrt.gerarId("material");
	                    }
	                } else {
	                    arrayIdsMateriaisInt[i] = userPrt.gerarId("material");
	                }
	            }

	            // 4. tipos de produto por item ('ROTATIVO' ou 'FISICO')
	            String[] partesTipos = (tiposProdutos != null && !tiposProdutos.trim().isEmpty())
	                ? java.util.Arrays.stream(tiposProdutos.split(","))
	                    .map(s -> s.trim().toUpperCase())
	                    .filter(s -> !s.isEmpty())
	                    .toArray(String[]::new)
	                : new String[0];
	            String atendimentoFormatado = (tipoAtendimento != null && !tipoAtendimento.trim().isEmpty())
	                ? tipoAtendimento.trim().toLowerCase()
	                : "entrega";
	            java.sql.Array sqlArrayMateriais = post.con.createArrayOf("text", arrayMateriais);
	            java.sql.Array sqlArrayIdsMateriais = post.con.createArrayOf("integer", arrayIdsMateriaisInt);
	            java.sql.Array sqlArrayQtds = post.con.createArrayOf("integer", arrayQtdsInt);
	            int utilizaRand = userPrt.gerarId("pedido");
	            String sqlInsertPedido = "INSERT INTO public.pedido (" +
	                "id_pedido, vendedor, aprovacao, status_pedido, cliente, data_pedido, " +
	                "valor_total, nomematerial, idmaterial, qtdmaterial, tipo_atendimento) " +
	                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
	            String sqlInsertItem = "INSERT INTO public.item_pedido (" +
	                "id_item, quantidade, preco_unitario, estoque, pedido, tipo_produto) " +
	                "VALUES (?, ?, ?, ?, ?, ?)";
	            boolean autoCommitAnterior = post.con.getAutoCommit();
	            post.con.setAutoCommit(false);
	            try {
	                try (PreparedStatement psPedido = post.con.prepareStatement(sqlInsertPedido)) {
	                    psPedido.setInt(1, utilizaRand);
	                    psPedido.setInt(2, vendedor);
	                    psPedido.setBoolean(3, aprovacao);
	                    psPedido.setBoolean(4, statusPedido);
	                    psPedido.setInt(5, cliente);
	                    psPedido.setString(6, dataPedido);
	                    psPedido.setDouble(7, valorTotal);
	                    psPedido.setArray(8, sqlArrayMateriais);
	                    psPedido.setArray(9, sqlArrayIdsMateriais);
	                    psPedido.setArray(10, sqlArrayQtds);
	                    psPedido.setString(11, atendimentoFormatado);
	                    psPedido.executeUpdate();
	                }
	                int totalItens = Math.max(
	                    arrayMateriais.length,
	                    Math.max(arrayQtdsInt.length, arrayIdsMateriaisInt.length)
	                );
	                double precoUnitarioPadrao = (totalItens > 0) ? (valorTotal / totalItens) : valorTotal;
	                try (PreparedStatement psItem = post.con.prepareStatement(sqlInsertItem)) {
	                    for (int i = 0; i < totalItens; i++) {
	                        int idItem = userPrt.gerarId("item_pedido");
	                        int qtdItem = (i < arrayQtdsInt.length && arrayQtdsInt[i] != null) ? arrayQtdsInt[i] : 1;
	                        int idEstoqueOuMat = (i < arrayIdsMateriaisInt.length && arrayIdsMateriaisInt[i] != null)
	                            ? arrayIdsMateriaisInt[i]
	                            : userPrt.gerarId("estoque");

	                        String tipoProdItem;
	                        if (partesTipos.length == 0) {
	                            tipoProdItem = "ROTATIVO";
	                        } else if (i < partesTipos.length) {
	                            tipoProdItem = partesTipos[i];
	                        } else {
	                            // Se você passar um único tipo (ex.: "FISICO") para vários itens, reaproveita ele
	                            tipoProdItem = partesTipos[partesTipos.length - 1];
	                        }

	                        psItem.setInt(1, idItem);
	                        psItem.setInt(2, qtdItem);
	                        psItem.setDouble(3, precoUnitarioPadrao);
	                        psItem.setInt(4, idEstoqueOuMat);
	                        psItem.setInt(5, utilizaRand);
	                        psItem.setString(6, tipoProdItem);
	                        psItem.executeUpdate();
	                    }
	                }

	                post.con.commit();
	                JOptionPane.showMessageDialog(
	                    null,
	                    "Pedido e itens inseridos com sucesso! Código: " + utilizaRand +
	                    "\nAtendimento: " + atendimentoFormatado
	                );
	            } catch (SQLException ex) {
	                post.con.rollback();
	                throw ex;
	            } finally {
	                post.con.setAutoCommit(autoCommitAnterior);
	                if (sqlArrayMateriais != null) sqlArrayMateriais.free();
	                if (sqlArrayIdsMateriais != null) sqlArrayIdsMateriais.free();
	                if (sqlArrayQtds != null) sqlArrayQtds.free();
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
	}
	
	public static void selecionarPedido(int idPedido, int vendedor, boolean aprovacao, boolean statusPedido, int cliente, String dataPedido, double valorTotal, String nomeMaterial) {
		try {
            if (post.conC()) {
            	sql = "SELECT id_pedido, vendedor, cliente, data_pedido, valor_total, nomematerial FROM pedido ORDER BY id_pedido DESC";
                ps = post.con.prepareStatement(sql);
                rs = ps.executeQuery();
                StringBuilder sb = new StringBuilder();
                sb.append("========================================\n")
                  .append("       REGISTRO DE PEDIDOS EMITIDOS     \n")
                  .append("========================================\n\n");
                boolean temDados = false;
                while (rs.next()) {
                    temDados = true;
                    sb.append("> PEDIDO NUM: ").append(rs.getInt("id_pedido")).append("\n")
                      .append("  |-- Vendedor ID: ").append(rs.getInt("vendedor")).append("\n")
                      .append("  |-- Cliente ID: ").append(rs.getInt("cliente")).append("\n")
                      .append("  |-- Emissão: ").append(rs.getDate("data_pedido")).append("\n")
                      .append("  |-- Material: ").append(rs.getString("nomematerial")).append("\n")
                      .append(String.format("  |-- Valor Total: R$ %.2f\n", rs.getDouble("valor_total")))
                      .append("----------------------------------------\n");
                }
                rs.close();
                ps.close();
                
                if (temDados) {
                    visualizacao.exibirPainelScroll("Pedidos Encontrados", sb.toString(), 18, 34);
                } else {
                    JOptionPane.showMessageDialog(null, "Nenhum pedido encontrado no sistema.");
                }
            }
		}catch(SQLException e) {
			JOptionPane.showMessageDialog(null, "Erro: mal funcionamento no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
        	}	
	}
	
	// Sobrecarga para manter compatibilidade com chamadas de 9 parâmetros
	public static void atualizarPedido(
	        String objUpt,
	        int idPedido,
	        int vendedor,
	        boolean aprovacao,
	        boolean statusPedido,
	        int cliente,
	        String dataPedido,
	        double valorTotal,
	        String nomeMaterial) {
	    atualizarPedido(
	        objUpt, idPedido, vendedor, aprovacao, statusPedido,
	        cliente, dataPedido, valorTotal, nomeMaterial, ""
	    );
	}

	public static void atualizarPedido(
	        String objUpt,
	        int idPedido,
	        int vendedor,
	        boolean aprovacao,
	        boolean statusPedido,
	        int cliente,
	        String dataPedido,
	        double valorTotal,
	        String nomeMaterial,
	        String tipoAtendimento) {
	    java.sql.Array sqlArrayMateriais = null;
	    try {
	        if (post != null && post.conC() && post.con != null) {
	            String campo = (objUpt != null) ? objUpt.trim().toLowerCase() : "";
	            String sqlUpt = "";
	            Object valorUpt = null;
	            String tipoSql = "TEXT"; // "TEXT", "INT", "DOUBLE", "TEXT_ARRAY"

	            if ("vendedor".equals(campo)) {
	                sqlUpt = "UPDATE public.pedido SET vendedor = ? WHERE id_pedido = ?";
	                valorUpt = vendedor;
	                tipoSql = "INT";
	            } else if ("cliente".equals(campo)) {
	                sqlUpt = "UPDATE public.pedido SET cliente = ? WHERE id_pedido = ?";
	                valorUpt = cliente;
	                tipoSql = "INT";
	            } else if ("data".equals(campo) || "data do pedido".equals(campo)) {
	                sqlUpt = "UPDATE public.pedido SET data_pedido = ? WHERE id_pedido = ?";
	                valorUpt = dataPedido;
	                tipoSql = "TEXT";
	            } else if ("tipo de atendimento".equals(campo)) {
	                sqlUpt = "UPDATE public.pedido SET tipo_atendimento = ? WHERE id_pedido = ?";
	                valorUpt = (tipoAtendimento != null && !tipoAtendimento.trim().isEmpty())
	                    ? tipoAtendimento.trim().toLowerCase()
	                    : "entrega";
	                tipoSql = "TEXT";
	            } else if ("nome do material".equals(campo)) {
	                sqlUpt = "UPDATE public.pedido SET nomematerial = ? WHERE id_pedido = ?";
	                String[] arrayMateriais = (nomeMaterial != null && !nomeMaterial.trim().isEmpty())
	                    ? java.util.Arrays.stream(nomeMaterial.split(","))
	                        .map(String::trim)
	                        .filter(s -> !s.isEmpty())
	                        .toArray(String[]::new)
	                    : new String[0];
	                sqlArrayMateriais = post.con.createArrayOf("text", arrayMateriais);
	                valorUpt = sqlArrayMateriais;
	                tipoSql = "TEXT_ARRAY";
	            } else if ("valor total".equals(campo)) {
	                sqlUpt = "UPDATE public.pedido SET valor_total = ? WHERE id_pedido = ?";
	                valorUpt = valorTotal;
	                tipoSql = "DOUBLE";
	            } else {
	                return;
	            }

	            try (PreparedStatement psLocal = post.con.prepareStatement(sqlUpt)) {
	                switch (tipoSql) {
	                    case "TEXT":
	                        psLocal.setString(1, (String) valorUpt);
	                        break;
	                    case "INT":
	                        psLocal.setInt(1, (Integer) valorUpt);
	                        break;
	                    case "DOUBLE":
	                        psLocal.setDouble(1, (Double) valorUpt);
	                        break;
	                    case "TEXT_ARRAY":
	                        psLocal.setArray(1, (java.sql.Array) valorUpt);
	                        break;
	                }
	                psLocal.setInt(2, idPedido);
	                psLocal.executeUpdate();
	            }

	            JOptionPane.showMessageDialog(null, "Pedido de id " + idPedido + " atualizado com sucesso!");
	        }
	    } catch (SQLException e) {
	        JOptionPane.showMessageDialog(
	            null,
	            "Erro: mal funcionamento no banco de dados\n" + e.getMessage(),
	            "Erro SQL",
	            JOptionPane.ERROR_MESSAGE
	        );
	    } catch (NumberFormatException e) {
	        JOptionPane.showMessageDialog(
	            null,
	            "Erro: O ID deve conter apenas valores númericos válidos",
	            "Erro",
	            JOptionPane.ERROR_MESSAGE
	        );
	    } finally {
	        if (sqlArrayMateriais != null) {
	            try {
	                sqlArrayMateriais.free();
	            } catch (SQLException ignored) {
	            }
	        }
	    }
	}

	public void deletarPedido(int idPedido) {
	    if (post != null && post.conC() && post.con != null) {
	        boolean autoCommitAnterior = true;
	        try {
	            autoCommitAnterior = post.con.getAutoCommit();
	            post.con.setAutoCommit(false);

	            // 1. Deleta os itens do pedido primeiro (devido à chave estrangeira)
	            String sqlItens = "DELETE FROM item_pedido WHERE pedido = ?";
	            try (PreparedStatement psItens = post.con.prepareStatement(sqlItens)) {
	                psItens.setInt(1, idPedido);
	                psItens.executeUpdate();
	            }

	            // 2. Deleta o pedido principal
	            String sqlPedido = "DELETE FROM pedido WHERE id_pedido = ?";
	            int linhasAfetadas = 0;
	            try (PreparedStatement psPedido = post.con.prepareStatement(sqlPedido)) {
	                psPedido.setInt(1, idPedido);
	                linhasAfetadas = psPedido.executeUpdate();
	            }

	            if (linhasAfetadas > 0) {
	                post.con.commit();
	                JOptionPane.showMessageDialog(null, "Pedido ID " + idPedido + " deletado com sucesso!");
	            } else {
	                post.con.rollback();
	                JOptionPane.showMessageDialog(null, "Pedido não encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
	            }
	        } catch (SQLException e) {
	            try {
	                if (post.con != null) post.con.rollback();
	            } catch (SQLException ex) {
	                ex.printStackTrace();
	            }
	            JOptionPane.showMessageDialog(null, "Erro ao deletar o pedido: " + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
	        } finally {
	            try {
	                if (post.con != null && !post.con.isClosed()) {
	                    post.con.setAutoCommit(autoCommitAnterior);
	                }
	            } catch (SQLException ignored) {
	            }
	        }
	    } else {
	        JOptionPane.showMessageDialog(null, "Erro de conexão com o banco de dados.", "Erro", JOptionPane.ERROR_MESSAGE);
	    }
	}
	
	public static void inserirOrcamento(
	        int id_orcamento,
	        String nome_cliente,
	        int id_cliente,
	        String endereco,
	        String telefone,
	        String nome_materiais,
	        String id_materiais,
	        String qtd_materiais,
	        double valor_total,
	        int vendedor) {
	    inserirOrcamento(
	        id_orcamento, nome_cliente, id_cliente, endereco, telefone,
	        nome_materiais, id_materiais, qtd_materiais, valor_total, vendedor,
	        "entrega", "ROTATIVO"
	    );
	}

	public static void inserirOrcamento(
	        int id_orcamento,
	        String nome_cliente,
	        int id_cliente,
	        String endereco,
	        String telefone,
	        String nome_materiais,
	        String id_materiais,
	        String qtd_materiais,
	        double valor_total,
	        int vendedor,
	        String tipo_atendimento,
	        String tipos_produtos) {
	    java.sql.Array sqlArrayMateriais = null;
	    java.sql.Array sqlArrayIdsMateriais = null;
	    java.sql.Array sqlArrayQtds = null;

	    try {
	        if (post == null || post.con == null || !post.conC()) {
	            JOptionPane.showMessageDialog(
	                null,
	                "Sem conexão ativa com o banco de dados.",
	                "Conexão",
	                JOptionPane.WARNING_MESSAGE
	            );
	            return;
	        }

	        id_orcamento = userPrt.gerarId("orcamento");

	        String atendimentoFormatado = (tipo_atendimento != null && !tipo_atendimento.trim().isEmpty())
	            ? tipo_atendimento.trim().toLowerCase()
	            : "entrega";

	        String telefoneLimpo = (telefone != null) ? telefone.trim() : "";
	        if (telefoneLimpo.length() > 13) {
	            telefoneLimpo = telefoneLimpo.substring(0, 13);
	        }

	        String enderecoLimpo = (endereco != null) ? endereco.trim() : "";
	        if (enderecoLimpo.length() > 170) {
	            enderecoLimpo = enderecoLimpo.substring(0, 170);
	        }

	        String nomeCliLimpo = (nome_cliente != null) ? nome_cliente.trim() : "";

	        String[] arrayMateriais = (nome_materiais != null && !nome_materiais.trim().isEmpty())
	            ? java.util.Arrays.stream(nome_materiais.split(","))
	                .map(String::trim)
	                .filter(s -> !s.isEmpty())
	                .toArray(String[]::new)
	            : new String[0];

	        String[] arrayQtdsTexto = (qtd_materiais != null && !qtd_materiais.trim().isEmpty())
	            ? java.util.Arrays.stream(qtd_materiais.split(","))
	                .map(String::trim)
	                .filter(s -> !s.isEmpty())
	                .toArray(String[]::new)
	            : new String[0];

	        String[] partesIds = (id_materiais != null && !id_materiais.trim().isEmpty())
	            ? java.util.Arrays.stream(id_materiais.split(","))
	                .map(String::trim)
	                .filter(s -> !s.isEmpty())
	                .toArray(String[]::new)
	            : new String[0];

	        String[] arrayIdsMateriaisStr = new String[arrayMateriais.length];
	        for (int i = 0; i < arrayMateriais.length; i++) {
	            if (i < partesIds.length) {
	                arrayIdsMateriaisStr[i] = partesIds[i];
	            } else {
	                arrayIdsMateriaisStr[i] = String.valueOf(userPrt.gerarId("material"));
	            }
	        }

	        sqlArrayMateriais = post.con.createArrayOf("text", arrayMateriais);
	        sqlArrayIdsMateriais = post.con.createArrayOf("text", arrayIdsMateriaisStr);
	        sqlArrayQtds = post.con.createArrayOf("text", arrayQtdsTexto);

	        String sqlInsert = "INSERT INTO public.orcamento (" +
	            "id_orcamento, nome_cliente, id_cliente, telefone, endereco, " +
	            "nome_materiais, id_materiais, qtd_material, valor_total, vendedor, tipo_atendimento) " +
	            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

	        try (PreparedStatement psOrc = post.con.prepareStatement(sqlInsert)) {
	            psOrc.setInt(1, id_orcamento);
	            psOrc.setString(2, nomeCliLimpo);
	            psOrc.setInt(3, id_cliente);
	            psOrc.setString(4, telefoneLimpo);
	            psOrc.setString(5, enderecoLimpo);
	            psOrc.setArray(6, sqlArrayMateriais);
	            psOrc.setArray(7, sqlArrayIdsMateriais);
	            psOrc.setArray(8, sqlArrayQtds);
	            psOrc.setDouble(9, valor_total);
	            psOrc.setInt(10, vendedor);
	            psOrc.setString(11, atendimentoFormatado);
	            psOrc.executeUpdate();
	        }

	        JOptionPane.showMessageDialog(
	            null,
	            "Orçamento com id " + id_orcamento + " (" + atendimentoFormatado + ") adicionado com sucesso!"
	        );
	    } catch (SQLException e) {
	        e.printStackTrace();
	        JOptionPane.showMessageDialog(
	            null,
	            "Erro SQL [" + e.getSQLState() + "]: " + e.getMessage(),
	            "Erro SQL",
	            JOptionPane.ERROR_MESSAGE
	        );
	    } catch (Exception e) {
	        e.printStackTrace();
	        JOptionPane.showMessageDialog(
	            null,
	            "Erro inesperado ao inserir orçamento: " + e.getMessage(),
	            "Erro",
	            JOptionPane.ERROR_MESSAGE
	        );
	    } finally {
	        try {
	            if (sqlArrayMateriais != null) sqlArrayMateriais.free();
	            if (sqlArrayIdsMateriais != null) sqlArrayIdsMateriais.free();
	            if (sqlArrayQtds != null) sqlArrayQtds.free();
	        } catch (SQLException ignored) {
	        }
	    }
	}

	private static String formatarArraySql(java.sql.Array arr) throws SQLException {
	    if (arr == null) return "";
	    try {
	        Object raw = arr.getArray();
	        if (raw instanceof Object[]) {
	            return java.util.Arrays.stream((Object[]) raw)
	                .map(obj -> obj == null ? "" : String.valueOf(obj))
	                .filter(s -> !s.isEmpty())
	                .collect(java.util.stream.Collectors.joining(", "));
	        }
	        return String.valueOf(raw);
	    } finally {
	        arr.free();
	    }
	}

	public static void selecionarOrcamento(
	        int id_orcamento,
	        String nome_cliente,
	        int id_cliente,
	        String endereco,
	        String telefone,
	        String nome_materiais,
	        String id_materiais,
	        String qtd_materiais,
	        double valor_total,
	        int vendedor) {
	    String sqlSelect = "SELECT id_orcamento, nome_cliente, id_cliente, telefone, endereco, " +
	                       "nome_materiais, id_materiais, qtd_material, valor_total, vendedor, tipo_atendimento " +
	                       "FROM public.orcamento ORDER BY id_orcamento DESC";

	    try {
	        if (post != null && post.conC() && post.con != null) {
	            try (PreparedStatement psSelect = post.con.prepareStatement(sqlSelect);
	                 ResultSet rsSelect = psSelect.executeQuery()) {

	                StringBuilder sb = new StringBuilder();
	                sb.append("================================\n")
	                  .append("    REGISTRO DE ORÇAMENTOS FEITOS  \n")
	                  .append("================================\n");

	                boolean temDados = false;
	                while (rsSelect.next()) {
	                    temDados = true;

	                    String qtdFormatada = formatarArraySql(rsSelect.getArray("qtd_material"));
	                    String materiaisFormatados = formatarArraySql(rsSelect.getArray("nome_materiais"));
	                    String idFormatados = formatarArraySql(rsSelect.getArray("id_materiais"));

	                    String tipoAtend = rsSelect.getString("tipo_atendimento");
	                    if (tipoAtend == null || tipoAtend.trim().isEmpty()) {
	                        tipoAtend = "não informado";
	                    }

	                    sb.append("> ID do orçamento: ").append(rsSelect.getInt("id_orcamento")).append("\n")
	                      .append("  |-- Atendimento: ").append(tipoAtend).append("\n")
	                      .append("  |-- Cliente ID: ").append(rsSelect.getInt("id_cliente")).append("\n")
	                      .append("  |-- Vendedor ID: ").append(rsSelect.getInt("vendedor")).append("\n")
	                      .append("  |-- Nome do cliente: ").append(rsSelect.getString("nome_cliente")).append("\n")
	                      .append("  |-- Telefone do cliente: ").append(rsSelect.getString("telefone")).append("\n")
	                      .append("  |-- Endereco do cliente: ").append(rsSelect.getString("endereco")).append("\n")
	                      .append("  |-- Materiais: ").append(materiaisFormatados).append("\n")
	                      .append("  |-- Quantidade dos materiais: ").append(qtdFormatada).append("\n")
	                      .append("  |-- ID dos materiais: ").append(idFormatados).append("\n")
	                      .append(String.format("  |-- Valor Total: R$ %.2f\n", rsSelect.getDouble("valor_total")))
	                      .append("--------------------------------\n");
	                }

	                if (temDados) {
	                    visualizacao.exibirPainelScroll("Orcamentos Encontrados", sb.toString(), 18, 34);
	                } else {
	                    JOptionPane.showMessageDialog(null, "Nenhum orcamento encontrado no sistema.");
	                }
	            }
	        }
	    } catch (SQLException e) {
	        JOptionPane.showMessageDialog(
	            null,
	            "Erro: mal funcionamento no banco de dados\n" + e.getMessage(),
	            "Erro SQL",
	            JOptionPane.ERROR_MESSAGE
	        );
	    } catch (NumberFormatException e) {
	        JOptionPane.showMessageDialog(null, "Erro: O Id deve conter apenas valores númericos válidos", "Erro", JOptionPane.ERROR_MESSAGE);
	    }
	}

	// Mantém compatibilidade com chamadas antigas de 11 parâmetros
	public static void atualizarOrcamento(
	        String objAtz, int id_orcamento, String nome_cliente, int id_cliente,
	        String endereco, String telefone, String nome_materiais, String id_materiais,
	        String qtd_materiais, double valor_total, int vendedor) {
	    atualizarOrcamento(
	        objAtz, id_orcamento, nome_cliente, id_cliente, endereco, telefone,
	        nome_materiais, id_materiais, qtd_materiais, valor_total, vendedor, ""
	    );
	}

	public static void atualizarOrcamento(
	        String objAtz, int id_orcamento, String nome_cliente, int id_cliente,
	        String endereco, String telefone, String nome_materiais, String id_materiais,
	        String qtd_materiais, double valor_total, int vendedor, String tipo_atendimento) {
	    try {
	        if (post != null && post.conC() && post.con != null) {
	            String coluna = "";
	            Object valor = null;
	            String tipoSql = "TEXT";
	            java.sql.Array sqlArrayTemp = null;
	            java.sql.Array sqlArrayIdsTemp = null;
	            java.sql.Array sqlArrayQtdsTemp = null;

	            switch (objAtz) {
	                case "nome do cliente":
	                    coluna = "nome_cliente";
	                    valor = nome_cliente;
	                    tipoSql = "TEXT";
	                    break;

	                case "endereço do cliente":
	                    coluna = "endereco";
	                    valor = endereco;
	                    tipoSql = "TEXT";
	                    break;

	                case "telefone do cliente":
	                    coluna = "telefone";
	                    valor = telefone;
	                    tipoSql = "TEXT";
	                    break;

	                case "tipo de atendimento":
	                    coluna = "tipo_atendimento";
	                    valor = (tipo_atendimento != null && !tipo_atendimento.trim().isEmpty())
	                        ? tipo_atendimento.trim().toLowerCase()
	                        : "entrega";
	                    tipoSql = "TEXT";
	                    break;

	                case "nome dos materiais": {
	                    String[] arrMateriais = (nome_materiais != null && !nome_materiais.trim().isEmpty())
	                        ? java.util.Arrays.stream(nome_materiais.split(","))
	                            .map(String::trim)
	                            .filter(s -> !s.isEmpty())
	                            .toArray(String[]::new)
	                        : new String[0];

	                    String[] arrIds = (id_materiais != null && !id_materiais.trim().isEmpty())
	                        ? java.util.Arrays.stream(id_materiais.split(","))
	                            .map(String::trim)
	                            .filter(s -> !s.isEmpty())
	                            .toArray(String[]::new)
	                        : new String[0];

	                    String[] arrQtds = (qtd_materiais != null && !qtd_materiais.trim().isEmpty())
	                        ? java.util.Arrays.stream(qtd_materiais.split(","))
	                            .map(String::trim)
	                            .filter(s -> !s.isEmpty())
	                            .toArray(String[]::new)
	                        : new String[0];

	                    sqlArrayTemp = post.con.createArrayOf("text", arrMateriais);
	                    sqlArrayIdsTemp = post.con.createArrayOf("text", arrIds);
	                    sqlArrayQtdsTemp = post.con.createArrayOf("text", arrQtds);

	                    String sqlMatCompleto = "UPDATE public.orcamento " +
	                        "SET nome_materiais = ?, id_materiais = ?, qtd_material = ?, valor_total = ? " +
	                        "WHERE id_orcamento = ?";
	                    try (PreparedStatement psMat = post.con.prepareStatement(sqlMatCompleto)) {
	                        psMat.setArray(1, sqlArrayTemp);
	                        psMat.setArray(2, sqlArrayIdsTemp);
	                        psMat.setArray(3, sqlArrayQtdsTemp);
	                        psMat.setDouble(4, valor_total);
	                        psMat.setInt(5, id_orcamento);
	                        psMat.executeUpdate();
	                    } finally {
	                        if (sqlArrayTemp != null) sqlArrayTemp.free();
	                        if (sqlArrayIdsTemp != null) sqlArrayIdsTemp.free();
	                        if (sqlArrayQtdsTemp != null) sqlArrayQtdsTemp.free();
	                    }
	                    JOptionPane.showMessageDialog(null, "Materiais e total do orçamento atualizados com sucesso!");
	                    return;
	                }

	                case "quantidade dos materiais": {
	                    coluna = "qtd_material";
	                    String[] arrQtds = (qtd_materiais != null && !qtd_materiais.trim().isEmpty())
	                        ? java.util.Arrays.stream(qtd_materiais.split(","))
	                            .map(String::trim)
	                            .filter(s -> !s.isEmpty())
	                            .toArray(String[]::new)
	                        : new String[0];
	                    sqlArrayTemp = post.con.createArrayOf("text", arrQtds);
	                    valor = sqlArrayTemp;
	                    tipoSql = "TEXT_ARRAY";
	                    break;
	                }

	                case "valor total":
	                    coluna = "valor_total";
	                    valor = valor_total;
	                    tipoSql = "DOUBLE";
	                    break;

	                case "id do vendedor":
	                    coluna = "vendedor";
	                    valor = vendedor;
	                    tipoSql = "INT";
	                    break;

	                default:
	                    return;
	            }

	            try {
	                if (objAtz.equals("nome do cliente") || objAtz.equals("endereço do cliente") || objAtz.equals("telefone do cliente")) {
	                    String colunaCli = objAtz.equals("nome do cliente")
	                        ? "nome"
	                        : (objAtz.equals("endereço do cliente") ? "endereco" : "telefone");

	                    String sqlCli = "UPDATE public.cliente SET " + colunaCli + " = ? WHERE id_cliente = ?";
	                    try (PreparedStatement psCli = post.con.prepareStatement(sqlCli)) {
	                        psCli.setString(1, (String) valor);
	                        psCli.setInt(2, id_cliente);
	                        psCli.executeUpdate();
	                    }
	                }

	                String sqlUpdate = "UPDATE public.orcamento SET " + coluna + " = ? WHERE id_orcamento = ?";
	                try (PreparedStatement psOrc = post.con.prepareStatement(sqlUpdate)) {
	                    switch (tipoSql) {
	                        case "TEXT":
	                            psOrc.setString(1, (String) valor);
	                            break;
	                        case "TEXT_ARRAY":
	                            psOrc.setArray(1, (java.sql.Array) valor);
	                            break;
	                        case "INT":
	                            psOrc.setInt(1, (Integer) valor);
	                            break;
	                        case "DOUBLE":
	                            psOrc.setDouble(1, (Double) valor);
	                            break;
	                    }
	                    psOrc.setInt(2, id_orcamento);
	                    psOrc.executeUpdate();
	                }

	                JOptionPane.showMessageDialog(null, "Campo '" + objAtz + "' atualizado com sucesso!");
	            } finally {
	                if (sqlArrayTemp != null) {
	                    sqlArrayTemp.free();
	                }
	            }
	        }
	    } catch (SQLException e) {
	        JOptionPane.showMessageDialog(
	            null,
	            "Erro: mal funcionamento no banco de dados\n" + e.getMessage(),
	            "Erro SQL",
	            JOptionPane.ERROR_MESSAGE
	        );
	    } catch (NumberFormatException e) {
	        JOptionPane.showMessageDialog(null, "Erro: ID deve ter apenas valores númericos válidos", "Erro", JOptionPane.ERROR_MESSAGE);
	    }
	}
	
	public static void deletarOrcamento(int id_orcamento, String nome_cliente, int id_cliente, String endereco, String telefone, String nome_materiais, String id_materiais, String qtd_materiais, double valor_total, int vendedor) {
		try {
            if (post.conC()) {
            	String sqlDelete = "DELETE FROM orcamento WHERE id_pedido = ?"; // Ajustado para id_orcamento se necessário
                ps = post.con.prepareStatement("DELETE FROM orcamento WHERE id_orcamento = ?");
                ps.setInt(1, id_orcamento);
                ps.execute();
                ps.close();
                JOptionPane.showMessageDialog(null, "Orçamento deletado com sucesso!");
            }
		}catch(SQLException e) {
			JOptionPane.showMessageDialog(null, "Erro: mal funcionamento no banco de dados","Erro SQL", JOptionPane.ERROR_MESSAGE);
        	}	catch(NumberFormatException e) {
			JOptionPane.showMessageDialog(null, "Erro: id deve ter apenas valores númericos válidos" , "Erro", JOptionPane.ERROR_MESSAGE);
        	}	
	}

    public void buscarPedidos(){
        try {
            if(post.conC()){
                String sql = "SELECT id_pedido, nomematerial, data_pedido, vendedor, aprovacao, cliente FROM pedido ORDER BY data_pedido DESC";
                ps = post.con.prepareStatement(sql);
                rs = ps.executeQuery();
              
                StringBuilder msgAgend = new StringBuilder();
                msgAgend.append("============================\n")
                      .append("    Situacao dos pedidos    \n")
                      .append("============================\n");
              
                boolean Dados = false;
                while (rs.next()) {
                    Dados = true;
                    msgAgend.append(">ID do pedido: ").append(rs.getInt("id_pedido")).append("\n")
                            .append("  |-- Id do vendedor: ").append(rs.getInt("vendedor")).append("\n")
                            .append("  |-- Id do cliente: ").append(rs.getInt("cliente")).append("\n")
                            .append("  |-- nome dos materiais: ").append(rs.getString("nomematerial")).append("\n")
                            .append("  |-- status_pedido: ").append(rs.getBoolean("aprovacao") ? "Aprovado" : "Não aprovado").append("\n")
                            .append("  |-- Emissão: ").append(rs.getString("data_pedido")).append("\n")
                            .append("---------------------------\n");
                }
                
                if (Dados) {
                    visualizacao.exibirPainelScroll("Situacao dos pedidos", msgAgend.toString(), 18, 32);
                } else {
                    JOptionPane.showMessageDialog(null, "Nenhum pedido localizado.");
                }
                
                rs.close();
                ps.close(); // Fechamento recomendado do PreparedStatement
                post.con.close();
            }
        } catch(SQLException e){
        	JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static String diferenciarAtendimento(int idPedido) {
    	String tipo = "";
    	 try {
             if(post.conC()){
                 String sql = "SELECT tipo_atendimento FROM pedido WHERE id_pedido = ?";
                 ps = post.con.prepareStatement(sql);
                 ps.setInt(1, idPedido);
                 rs = ps.executeQuery();

                 boolean Dados = false;
                 
                 while (rs.next()) {
                     Dados = true;
                     tipo = rs.getString("tipo_atendimento");
                 }
                 if (Dados) {
                     return (tipo);
                 } else {
                     JOptionPane.showMessageDialog(null, "Nenhum funcionário localizado.");
                 }
                 rs.close();
                 ps.close(); // Fechamento recomendado do PreparedStatement
                 post.con.close();
             }
         } catch(SQLException e){
         	JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
         	return null;
         }
		 return tipo;
    }
    
    public static String adicionarInstalador() {
        String sql = "SELECT nome, disponibilidade FROM instalador ORDER BY nome";
        StringBuilder msgAgend = new StringBuilder();
        boolean Dados = false;
        msgAgend.append("===========================================\n")
                .append("               Instaladores                \n")
                .append("===========================================\n");

        if (post != null && post.conC() && post.con != null) {
            try (PreparedStatement ps1 = post.con.prepareStatement(sql);
                 ResultSet rs1 = ps1.executeQuery()) {
                while (rs1.next()) {
                    Dados = true;
                    msgAgend.append(">Nome do instalador: ").append(rs1.getString("nome")).append("\n")
                            .append("  |-- disponibilidade do instalador: ")
                            .append(rs1.getBoolean("disponibilidade") ? "Disponivel" : "Não Disponivel").append("\n")
                            .append("----------------------------------------\n");
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
        String instaladorEncontrado = "";
        if (!Dados) {
            JOptionPane.showMessageDialog(null, "Nenhum instalador encontrado!");
            return null;
        } else {
        	instaladorEncontrado = visualizacao.adicionarInstaladoraoPedido("Instaladores disponíveis", msgAgend, 18, 32);
        }
        return instaladorEncontrado;
    } 
    public void procurarInstalador() {
        if (post == null || post.con == null || !post.conC()) {
            JOptionPane.showMessageDialog(null, "Erro de conexão com o banco de dados.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql = "SELECT id_agendamento, instalador FROM public.agendamento ORDER BY id_agendamento";
        StringBuilder msgAgend = new StringBuilder();
        msgAgend.append("===============================\n")
                .append("         Instaladores          \n")
                .append("===============================\n");

        boolean dados = false;
        try (PreparedStatement psInst = post.con.prepareStatement(sql);
             ResultSet rsInst = psInst.executeQuery()) {
            while (rsInst.next()) {
                dados = true;
                String nomeInst = rsInst.getString("instalador");
                msgAgend.append(">ID do agendamento: ").append(rsInst.getInt("id_agendamento")).append("\n")
                        .append("  |-- nome do instalador: ")
                        .append((nomeInst != null && !nomeInst.trim().isEmpty()) ? nomeInst : "Não atribuído").append("\n")
                        .append("----------------------------------------\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Erro na operação: " + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (dados) {
            visualizacao.atualizarInstalador("Instaladores", msgAgend.toString(), 18, 32);
        } else {
            JOptionPane.showMessageDialog(null, "Nenhum instalador localizado.");
        }
    }
    
    public void procurarEntregador() {
        if (post == null || post.con == null || !post.conC()) {
            JOptionPane.showMessageDialog(null, "Erro de conexão com o banco de dados.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String sql = "SELECT id_agendamento, entregador FROM public.agendamento ORDER BY id_agendamento";
        StringBuilder msgAgend = new StringBuilder();
        msgAgend.append("===========================================\n")
                .append("                Entregadores               \n")
                .append("===========================================\n");
        boolean dados = false;
        try (PreparedStatement psEnt = post.con.prepareStatement(sql);
             ResultSet rsEnt = psEnt.executeQuery()) {
            while (rsEnt.next()) {
                dados = true;
                String nomeEnt = rsEnt.getString("entregador");
                msgAgend.append(">ID do agendamento: ").append(rsEnt.getInt("id_agendamento")).append("\n")
                        .append("  |-- nome do entregador: ")
                        .append((nomeEnt != null && !nomeEnt.trim().isEmpty()) ? nomeEnt : "Não atribuído").append("\n")
                        .append("----------------------------------------\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Erro na operação: " + e.getMessage(), "Erro SQL", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (dados) {
            visualizacao.atualizarEntregador("Entregadores", msgAgend.toString(), 18, 32);
        } else {
            JOptionPane.showMessageDialog(null, "Nenhum agendamento/entregador localizado.");
        }
    }
    public static String adicionarEntregador() {
        String sql = "SELECT nome, disponibilidade FROM public.entregadores ORDER BY nome";
        StringBuilder msgAgend = new StringBuilder();
        boolean dados = false;

        msgAgend.append("===========================================\n")
                .append("                Entregadores               \n")
                .append("===========================================\n");

        if (post != null && post.conC() && post.con != null) {
            try (PreparedStatement ps1 = post.con.prepareStatement(sql);
                 ResultSet rs1 = ps1.executeQuery()) {
                while (rs1.next()) {
                    dados = true;
                    msgAgend.append(">Nome do entregador: ").append(rs1.getString("nome")).append("\n")
                            .append("  |-- disponibilidade do entregador: ")
                            .append(rs1.getBoolean("disponibilidade") ? "Disponivel" : "Não Disponivel").append("\n")
                            .append("----------------------------------------\n");
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Erro: Erro no banco de dados", "Erro SQL", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
       String entregadorEncontrado= "";
        if (!dados) {
            JOptionPane.showMessageDialog(null, "Nenhum entregador encontrado!");
            return null;
        }else {
        	entregadorEncontrado = visualizacao.adicionarEntregadoraoPedido("Entregadores disponiveis", msgAgend, 18, 32);
        }
        return entregadorEncontrado;
    }
}

