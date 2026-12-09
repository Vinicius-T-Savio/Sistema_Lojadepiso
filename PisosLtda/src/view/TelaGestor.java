package view;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import service.EstoqueService;
import service.GestorService;
import service.UsuarioService;
import connection.Banco;
import javax.swing.JTextArea;


public class TelaGestor {
	private JFrame frmTopdecor;
	static UsuarioService userPrt = new UsuarioService();
	private Banco post;
	static GestorService gerirServ;
	public JTextArea infoGestor = new JTextArea();
	public JFrame getFrame() {
		return this.frmTopdecor;
	}
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TelaGestor window = new TelaGestor();
					window.frmTopdecor.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}
	public TelaGestor() {
		initialize();
	}
	private void initialize() {
		frmTopdecor = new JFrame();
		frmTopdecor.setResizable(false);
		frmTopdecor.setBounds(100, 100, 569, 344);
		frmTopdecor.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frmTopdecor.getContentPane().setLayout(null);
		JLabel lblGestor = new JLabel("Gestor");
		lblGestor.setHorizontalAlignment(SwingConstants.CENTER);
		lblGestor.setFont(new Font("Tahoma", Font.BOLD | Font.ITALIC, 18));
		lblGestor.setBounds(223, 20, 102, 22);
		frmTopdecor.getContentPane().add(lblGestor);
		JButton btnResumo = new JButton("Resumo Geral");
		btnResumo.setFont(new Font("Tahoma", Font.BOLD, 12));
		btnResumo.setBounds(209, 76, 128, 23);
		frmTopdecor.getContentPane().add(btnResumo);
		btnResumo.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				GestorService.mostrarGestor();
			}
		});
		JButton btEstoque = new JButton("Em estoque");
		btEstoque.setFont(new Font("Tahoma", Font.BOLD, 12));
		btEstoque.setBounds(209, 133, 128, 23);
		frmTopdecor.getContentPane().add(btEstoque);
		btEstoque.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String[] tipoEstoque = { "Rotativo", "Físico" };
		        String escolhaConsulta = (String) JOptionPane.showInputDialog(
		            null,
		            "Escolha o tipo de estoque para consultar:",
		            "Estoque",
		            JOptionPane.QUESTION_MESSAGE,
		            null,
		            tipoEstoque,
		            tipoEstoque[0]
		        );
		        if (escolhaConsulta == null) {
		            return;
		        }
		        if ("Físico".equals(escolhaConsulta)) {
		            EstoqueService.selecionarEstoqueFixo();
		        } else {
		            EstoqueService.selecionarEstoque(0, "", 0, "", "", "", "", 0.0, 0.0);
		        }
			}
		});
		JButton btGerenciar = new JButton("Gerenciar ");
		btGerenciar.setFont(new Font("Tahoma", Font.BOLD, 12));
		btGerenciar.setBounds(209, 194, 128, 22);
		frmTopdecor.getContentPane().add(btGerenciar);
		btGerenciar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
			    try {
			        String[] alts = {
			            "adicionar produto", "alterar produto", "deletar produto",
			            "visualizar usuarios", "adicionar usuario", "alterar usuario", "deletar usuario"
			        };
			        String alternativas = (String) JOptionPane.showInputDialog(
			            frmTopdecor,
			            "escolha a operaçao",
			            "gerenciar sistema",
			            JOptionPane.QUESTION_MESSAGE,
			            null,
			            alts,
			            alts[0]
			        );
			        if (alternativas == null) return;
			        String[] tipoEstoque = { "Rotativo", "Físico" };
			        int utilizaRand;
			        //Variáveis para produto_rotativo
			        String nome, tipo, tamanho, marca, encaixe, senha, cargo;
			        int id_tabela;
			        int qtd_fisica;
			        double preco;
			        double volume;
			        // Variáveis para produto_fixo
			        int idInsumoFixo;
			        String nomeInsumoFixo;
			        int qtdInsumoFixo;
			        String categoriaMaterialFixo;
			        String tamanhoInsumoFixo;
			        String unidadeMedidaFixo;
			        String marcaInsumoFixo;
			        String aplicacaoSuperficieFixo;
			        String rendimentoAproxFixo;
			        double precoInsumoFixo;
			        double volumePorCaixaFixo;
			        switch (alternativas) {
			            case "adicionar produto": {
			                String escolhaInsert = (String) JOptionPane.showInputDialog(
			                    frmTopdecor,
			                    "escolha o tipo de estoque",
			                    "Estoque",
			                    JOptionPane.QUESTION_MESSAGE,
			                    null,
			                    tipoEstoque,
			                    tipoEstoque[0]
			                );
			                if (escolhaInsert == null) break;
			                if ("Físico".equals(escolhaInsert)) {
			                    nomeInsumoFixo = JOptionPane.showInputDialog(frmTopdecor, "Digite o nome do insumo físico:");
			                    if (nomeInsumoFixo == null || nomeInsumoFixo.trim().isEmpty()) break;
			                    nomeInsumoFixo = nomeInsumoFixo.trim();
			                    qtdInsumoFixo = 0;
			                    boolean qtdFixaValida = false;
			                    while (!qtdFixaValida) {
			                        String qtdInput = JOptionPane.showInputDialog(frmTopdecor, "Digite a quantidade desse insumo:");
			                        if (qtdInput == null) {
			                            qtdFixaValida = false;
			                            break;
			                        }
			                        try {
			                            int qtdTemp = Integer.parseInt(qtdInput.trim());
			                            if (qtdTemp <= 0) {
			                                JOptionPane.showMessageDialog(
			                                    frmTopdecor,
			                                    "Não coloque números negativos ou menor do que 1 unidade.",
			                                    "Quantidade inválida",
			                                    JOptionPane.WARNING_MESSAGE
			                                );
			                            } else {
			                                qtdInsumoFixo = qtdTemp;
			                                qtdFixaValida = true;
			                            }
			                        } catch (NumberFormatException e1) {
			                            JOptionPane.showMessageDialog(
			                                frmTopdecor,
			                                "Digite apenas números inteiros (evite letras ou símbolos).",
			                                "Entrada inválida",
			                                JOptionPane.ERROR_MESSAGE
			                            );
			                        }
			                    }
			                    if (!qtdFixaValida) break;
			                    String[] categoriasMaterial = { "Manta", "Cola", "Silicone/Selante", "Bucha/Parafuso", "Espaçador", "Ferramenta" };
			                    categoriaMaterialFixo = (String) JOptionPane.showInputDialog(
			                        frmTopdecor,
			                        "Escolha a categoria do material:",
			                        "Categoria do Material",
			                        JOptionPane.QUESTION_MESSAGE,
			                        null,
			                        categoriasMaterial,
			                        categoriasMaterial[0]
			                    );
			                    if (categoriaMaterialFixo == null) break;
			                    String tamanhoInput = JOptionPane.showInputDialog(frmTopdecor, "Digite o tamanho/especificação (ex: 2mm, 4,5kg, 400ml, 8mm x 40mm):");
			                    if (tamanhoInput == null) break;
			                    tamanhoInsumoFixo = tamanhoInput.trim();
			                    String[] unidadesMedida = { "ROLO", "TUBO", "PACOTE", "UN", "METRO" };
			                    unidadeMedidaFixo = (String) JOptionPane.showInputDialog(
			                        frmTopdecor,
			                        "Escolha a unidade de medida:",
			                        "Unidade de Medida",
			                        JOptionPane.QUESTION_MESSAGE,
			                        null,
			                        unidadesMedida,
			                        unidadesMedida[0]
			                    );
			                    if (unidadeMedidaFixo == null) break;
			                    String marcaInput = JOptionPane.showInputDialog(frmTopdecor, "Digite a marca do insumo:");
			                    if (marcaInput == null) break;
			                    marcaInsumoFixo = marcaInput.trim();
			                    String aplicacaoInput = JOptionPane.showInputDialog(frmTopdecor, "Digite a aplicação/superfície (ex: Contrapiso, Alvenaria/Drywall):");
			                    if (aplicacaoInput == null) break;
			                    aplicacaoSuperficieFixo = aplicacaoInput.trim();
			                    String rendimentoInput = JOptionPane.showInputDialog(frmTopdecor, "Digite o rendimento aproximado (ex: 20m²/rolo, 10m lineares/tubo):");
			                    if (rendimentoInput == null) break;
			                    rendimentoAproxFixo = rendimentoInput.trim();
			                    precoInsumoFixo = 0.0;
			                    boolean precoFixoValido = false;
			                    while (!precoFixoValido) {
			                        String precoInput = JOptionPane.showInputDialog(frmTopdecor, "Digite o preço unitário do insumo:");
			                        if (precoInput == null) break;
			                        try {
			                            double precoTemp = Double.parseDouble(precoInput.trim().replace(",", "."));
			                            if (precoTemp < 0) {
			                                JOptionPane.showMessageDialog(frmTopdecor, "O preço não pode ser negativo.");
			                            } else {
			                                precoInsumoFixo = precoTemp;
			                                precoFixoValido = true;
			                            }
			                        } catch (NumberFormatException e3) {
			                            JOptionPane.showMessageDialog(frmTopdecor, "Digite um número válido para o preço.");
			                        }
			                    }
			                    if (!precoFixoValido) break;
			                    volumePorCaixaFixo = 0.0;
			                    boolean volumeFixoValido = false;
			                    while (!volumeFixoValido) {
			                        String volInput = JOptionPane.showInputDialog(frmTopdecor, "Digite o volume por caixa/embalagem (ex: 20.00 ou 0):");
			                        if (volInput == null) break;
			                        try {
			                            double volTemp = Double.parseDouble(volInput.trim().replace(",", "."));
			                            if (volTemp < 0) {
			                                JOptionPane.showMessageDialog(frmTopdecor, "O volume por caixa não pode ser negativo.");
			                            } else {
			                                volumePorCaixaFixo = volTemp;
			                                volumeFixoValido = true;
			                            }
			                        } catch (NumberFormatException e2) {
			                            JOptionPane.showMessageDialog(frmTopdecor, "Digite um número válido para o volume.");
			                        }
			                    }
			                    if (!volumeFixoValido) break;
			                    EstoqueService.inserirEstoqueFixo(
			                        0,
			                        nomeInsumoFixo,
			                        qtdInsumoFixo,
			                        categoriaMaterialFixo,
			                        tamanhoInsumoFixo,
			                        unidadeMedidaFixo,
			                        marcaInsumoFixo,
			                        aplicacaoSuperficieFixo,
			                        rendimentoAproxFixo,
			                        precoInsumoFixo,
			                        volumePorCaixaFixo
			                    );
			                } else {
			                    nome = JOptionPane.showInputDialog(frmTopdecor, "Digite o nome do produto a ser adicionado:");
			                    if (nome == null) break;
			                    qtd_fisica = 0;
			                    boolean quantidadeValida = false;
			                    while (!quantidadeValida) {
			                        String qtdInput = JOptionPane.showInputDialog(frmTopdecor, "Digite a quantidade desse produto:");
			                        if (qtdInput == null) {
			                            quantidadeValida = false;
			                            nome = null;
			                            break;
			                        }
			                        try {
			                            int qtdTemp = Integer.parseInt(qtdInput.trim());
			                            if (qtdTemp <= 0) {
			                                JOptionPane.showMessageDialog(
			                                    frmTopdecor,
			                                    "Não coloque números negativos ou menor do que 1 unidade.",
			                                    "Quantidade inválida",
			                                    JOptionPane.WARNING_MESSAGE
			                                );
			                            } else {
			                                qtd_fisica = qtdTemp;
			                                quantidadeValida = true;
			                            }
			                        } catch (NumberFormatException e1) {
			                            JOptionPane.showMessageDialog(
			                                frmTopdecor,
			                                "Digite apenas números inteiros (evite letras ou símbolos).",
			                                "Entrada inválida",
			                                JOptionPane.ERROR_MESSAGE
			                            );
			                        }
			                    }
			                    if (nome == null || !quantidadeValida) break;
			                    String[] tipos = { "piso laminado", "piso vinílico", "piso floorest", "persiana", "rodapé" };
			                    tipo = (String) JOptionPane.showInputDialog(
			                        frmTopdecor, "escolha o tipo de produto", "Tipos", JOptionPane.INFORMATION_MESSAGE, null, tipos, tipos[0]
			                    );
			                    if (tipo == null) break;
			                    String largura = JOptionPane.showInputDialog(frmTopdecor, "Digite a largura do produto em milimetros:");
			                    if (largura == null) break;
			                    String altura = JOptionPane.showInputDialog(frmTopdecor, "Digite o altura do produto em milimetros:");
			                    if (altura == null) break;
			                    String pecasPorcaixa = JOptionPane.showInputDialog(frmTopdecor, "Digite a quantidade de peças por caixa:");
			                    if (pecasPorcaixa == null) break;
			                    tamanho = largura.trim() + " X " + altura.trim() + " X " + pecasPorcaixa.trim();
			                    volume = 0;
			                    boolean volumeValido = false;
			                    while (!volumeValido) {
			                        String volInput = JOptionPane.showInputDialog(
			                            frmTopdecor, "Digite o volume do produto em metros quadrados (ex: 12.50):"
			                        );
			                        if (volInput == null) break;
			                        try {
			                            double volTemp = Double.parseDouble(volInput.trim().replace(",", "."));
			                            if (volTemp <= 0) {
			                                JOptionPane.showMessageDialog(frmTopdecor, "O volume deve ser maior que zero.");
			                            } else {
			                                volume = volTemp;
			                                volumeValido = true;
			                            }
			                        } catch (NumberFormatException e2) {
			                            JOptionPane.showMessageDialog(frmTopdecor, "Digite um número válido para o volume.");
			                        }
			                    }
			                    if (!volumeValido) break;
			                    marca = JOptionPane.showInputDialog(frmTopdecor, "Digite a marca do produto:");
			                    if (marca == null) break;
			                    encaixe = "";
			                    String[] encaixes = { "CLICK", "COLADO" };
			                    if (tipo.equals(tipos[0]) || tipo.equals(tipos[1])) {
			                        String encaixeEscolhido = (String) JOptionPane.showInputDialog(
			                            frmTopdecor, "escolha o tipo de encaixe:", "Encaixe", JOptionPane.INFORMATION_MESSAGE, null, encaixes, encaixes[0]
			                        );
			                        if (encaixeEscolhido == null) break;
			                        encaixe = encaixeEscolhido;
			                    }
			                    preco = 0;
			                    boolean precoValido = false;
			                    while (!precoValido) {
			                        String precoInput = JOptionPane.showInputDialog(frmTopdecor, "Digite o preço do produto:");
			                        if (precoInput == null) break;
			                        try {
			                            double precoTemp = Double.parseDouble(precoInput.trim().replace(",", "."));
			                            if (precoTemp < 0) {
			                                JOptionPane.showMessageDialog(frmTopdecor, "O preço não pode ser negativo.");
			                            } else {
			                                preco = precoTemp;
			                                precoValido = true;
			                            }
			                        } catch (NumberFormatException e3) {
			                            JOptionPane.showMessageDialog(frmTopdecor, "Digite um número válido para o preço.");
			                        }
			                    }
			                    if (!precoValido) break;
			                    EstoqueService.inserirEstoque(0, nome, qtd_fisica, tipo, tamanho, marca, encaixe, preco, volume);
			                }
			                break;
			            }
			            case "alterar produto": {
			                String escolhaAtz = (String) JOptionPane.showInputDialog(
			                    frmTopdecor,
			                    "escolha o tipo de estoque",
			                    "Estoque",
			                    JOptionPane.QUESTION_MESSAGE,
			                    null,
			                    tipoEstoque,
			                    tipoEstoque[0]
			                );
			                if (escolhaAtz == null) break;
			                if ("Físico".equals(escolhaAtz)) {
			                    String idFixoStr = JOptionPane.showInputDialog(frmTopdecor, "Digite o id do produto:");
			                    if (idFixoStr == null) break;
			                    idInsumoFixo = Integer.parseInt(idFixoStr.trim());
			                    String[] escolhasFixo = {
			                        "nome", "quantidade", "categoria", "tamanho", "unidade",
			                        "marca", "aplicacao", "rendimento", "preco", "volume"
			                    };
			                    String escolhaFixo = (String) JOptionPane.showInputDialog(
			                        frmTopdecor, "escolha o campo a alterar:", "Atualizar",
			                        JOptionPane.INFORMATION_MESSAGE, null, escolhasFixo, escolhasFixo[0]
			                    );
			                    if (escolhaFixo == null) break;
			                    EstoqueService.atualizarEstoqueFixo(escolhaFixo, idInsumoFixo);
			                } else {
			                    String idRotStr = JOptionPane.showInputDialog(frmTopdecor, "Digite o id do produto:");
			                    if (idRotStr == null) break;
			                    id_tabela = Integer.parseInt(idRotStr.trim());
			                    String[] escolhasRot = { "nome", "quantidade", "tipo", "tamanho", "marca", "encaixe", "preco", "volume" };
			                    String escolhaRot = (String) JOptionPane.showInputDialog(
			                        frmTopdecor, "escolha o campo a alterar:", "Atualizar",
			                        JOptionPane.INFORMATION_MESSAGE, null, escolhasRot, escolhasRot[0]
			                    );
			                    if (escolhaRot == null) break;
			                    EstoqueService.atualizarEstoque(escolhaRot, id_tabela, "", 0, "", "", "", "", 0, 0);
			                }
			                break;
			            }
			            case "deletar produto": {
			                String escolhaDel = (String) JOptionPane.showInputDialog(
			                    frmTopdecor,
			                    "escolha o tipo de estoque",
			                    "Estoque",
			                    JOptionPane.QUESTION_MESSAGE,
			                    null,
			                    tipoEstoque,
			                    tipoEstoque[0]
			                );
			                if (escolhaDel == null) break;
			                if ("Físico".equals(escolhaDel)) {
			                    String idFixoDelStr = JOptionPane.showInputDialog(frmTopdecor, "Digite o id do produto:");
			                    if (idFixoDelStr == null) break;
			                    idInsumoFixo = Integer.parseInt(idFixoDelStr.trim());
			                    EstoqueService.deletarEstoqueFixo(idInsumoFixo);
			                } else {
			                    String idRotDelStr = JOptionPane.showInputDialog(null, "Digite o id do produto:");
			                    if (idRotDelStr == null) break;
			                    id_tabela = Integer.parseInt(idRotDelStr.trim());
			                    EstoqueService.deletarEstoque(id_tabela, "", 0, "", "", "", "", 0, 0);
			                }
			                break;
			            }
			            case "visualizar usuarios":
			                gerirServ.selecionarUser(0, "", "", "");
			                break;
			            case "adicionar usuario":
			                String[] cargos = { "vendedor", "estoquista", "financeiro", "gestor", "instalador", "entregador" };
			                cargo = (String) JOptionPane.showInputDialog(
			                    frmTopdecor,
			                    "Digite o cargo do usuario a ser adicionado:",
			                    "Cargos",
			                    JOptionPane.INFORMATION_MESSAGE,
			                    null,
			                    cargos,
			                    cargos[0]
			                );
			                if (cargo == null) break;
			                nome = JOptionPane.showInputDialog(frmTopdecor, "Digite o nome do usuario a ser adicionado:");
			                if (nome == null || nome.trim().isEmpty()) break;
			                nome = nome.trim();
			                if ("entregador".equals(cargo)) {
			                    utilizaRand = userPrt.gerarId("entregadores");
			                    senha = "";
			                    gerirServ.inserirUser(utilizaRand, nome, senha, cargo);
			                } else if ("instalador".equals(cargo)) {
			                    utilizaRand = userPrt.gerarId("instaladores");
			                    senha = "";
			                    gerirServ.inserirUser(utilizaRand, nome, senha, cargo);
			                } else {
			                    utilizaRand = userPrt.gerarId("usuario");
			                    senha = JOptionPane.showInputDialog(frmTopdecor, "Digite a senha do usuario a ser adicionada:");
			                    if (senha == null || senha.trim().isEmpty()) break;
			                    gerirServ.inserirUser(utilizaRand, nome, senha.trim(), cargo);
			                }
			                break;
			            case "alterar usuario":
			                id_tabela = Integer.parseInt(JOptionPane.showInputDialog(frmTopdecor, "Digite o id do usuario a ser alterado:"));
			                String[] alts3 = { "nome", "senha", "cargo" };
			                alternativas = (String) JOptionPane.showInputDialog(
			                    frmTopdecor, "escolha o campo", "gerenciar sistema",
			                    JOptionPane.QUESTION_MESSAGE, null, alts3, alts3[0]
			                );
			                gerirServ.atualizarUser(id_tabela, "", "", "", alternativas);
			                break;
			            case "deletar usuario":
			                String inputId = JOptionPane.showInputDialog(frmTopdecor, "Digite o id do usuario a ser deletado:");
			                if (inputId == null || inputId.trim().isEmpty()) {
			                    break;
			                }
			                try {
			                    id_tabela = Integer.parseInt(inputId);
			                } catch (NumberFormatException e1) {
			                    JOptionPane.showMessageDialog(frmTopdecor, "ID inválido! Digite apenas números.", "Erro", JOptionPane.ERROR_MESSAGE);
			                    break;
			                }
			                String[] alts4 = { "vendedor", "estoquista", "financeiro", "gestor" };
			                alternativas = (String) JOptionPane.showInputDialog(
			                    frmTopdecor, "escolha o cargo do usuario", "gerenciar sistema",
			                    JOptionPane.QUESTION_MESSAGE, null, alts4, alts4[0]
			                );
			                if (alternativas == null) {
			                    JOptionPane.showMessageDialog(frmTopdecor, "Exclusão cancelada.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
			                    break;
			                }
			                gerirServ.deletarUser(id_tabela, "", "", alternativas);
			                break;
			            default:
			                break;
			        }
			    } catch (NumberFormatException e5) {
			        JOptionPane.showMessageDialog(null, "O ID digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
			    }
			}
		});
		JButton btnSair = new JButton("Sair");
		btnSair.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				System.exit(0);
			}
		});
		btnSair.setFont(new Font("Tahoma", Font.BOLD, 12));
		btnSair.setBounds(443, 274, 102, 23);
		frmTopdecor.getContentPane().add(btnSair);
		JLabel informações = new JLabel("informações");
		informações.setFont(new Font("Tahoma", Font.PLAIN, 19));
		informações.setBounds(404, 19, 111, 22);
		frmTopdecor.getContentPane().add(informações);
		infoGestor.setEnabled(false);
		infoGestor.setFocusable(false);
		infoGestor.setColumns(20);
		infoGestor.setRows(20);
		infoGestor.setBounds(403, 51, 112, 78);
		frmTopdecor.getContentPane().add(infoGestor);
	}
}
