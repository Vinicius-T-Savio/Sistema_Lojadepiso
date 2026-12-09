package view;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import service.EstoqueService;
import service.Visualizacao;
import javax.swing.JTextArea;
public class TelaEstoque {
   private JFrame frmTopdecor;
   private Random rd;
   public JTextArea infoEstoque = new JTextArea();
   public JFrame getFrame() {
       return this.frmTopdecor;
   }
   public static void main(String[] args) {
       EventQueue.invokeLater(new Runnable() {
           public void run() {
               try {
                   TelaEstoque window = new TelaEstoque();
                   window.frmTopdecor.setVisible(true);
               } catch (Exception e) {
                   e.printStackTrace();
               }
           }
       });
   }
   public TelaEstoque() {
       initialize();
   }
   private void initialize() {
       frmTopdecor = new JFrame();
       frmTopdecor.setResizable(false);
       frmTopdecor.setBounds(100, 100, 569, 344);
       frmTopdecor.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
       frmTopdecor.getContentPane().setLayout(null);
       // Rótulo: Título
       JLabel lblNewLabel = new JLabel("Estoque");
       lblNewLabel.setFont(new Font("Tahoma", Font.BOLD | Font.ITALIC, 18));
       lblNewLabel.setHorizontalAlignment(SwingConstants.CENTER);
       lblNewLabel.setBounds(231, 24, 102, 22);
       frmTopdecor.getContentPane().add(lblNewLabel);
       // Botão: Em estoque
       JButton btnEmEstoque = new JButton("Em estoque");
       btnEmEstoque.setFont(new Font("Tahoma", Font.BOLD, 12));
       btnEmEstoque.setBounds(211, 71, 143, 23);
       btnEmEstoque.addActionListener(new ActionListener() {
       	
       	public void actionPerformed(ActionEvent e) {
				try {
				String[] alts = { "adicionar produto", "selecionar produto"};
				String alternativas = (String) JOptionPane.showInputDialog(frmTopdecor, "escolha a operaçao", "Estoque", JOptionPane.QUESTION_MESSAGE, null, alts, alts[0]);
				int utilizaRand;
				//variáveis para a tabela produto_rotativo
				String nome, tipo, tamanho, marca, encaixe;
				int id_tabela;
				int qtd_fisica;
				double preco;
				double volume;
				
				// Variáveis para a tabela produto_fixo
				int idInsumoFixo = 0;
				String nomeInsumoFixo = "";
				int qtdInsumoFixo = 0;
				String tipoInsumoFixo = "";
				String categoriaMaterialFixo = "";
				String tamanhoInsumoFixo = "";
				String unidadeMedidaFixo = "";
				String marcaInsumoFixo = "";
				String aplicacaoSuperficieFixo = "";
				String rendimentoAproxFixo = "";
				double precoInsumoFixo = 0.0;
				double volumePorCaixaFixo = 0.0;
				
				if (alternativas == null) return;
				String[] tipoEstoque = {"Físico", "Rotativo"};
				switch (alternativas) {
				
					case "adicionar produto":
						
						String escolhaInsert = (String) JOptionPane.showInputDialog(frmTopdecor, "escolha o tipo de estoque", "Estoque", JOptionPane.QUESTION_MESSAGE, null, tipoEstoque, tipoEstoque[0]);
							if(escolhaInsert.equals("Físico")) {
								nomeInsumoFixo = Visualizacao.pedirDados("Digite o nome do insumo físico:");
							    if (nomeInsumoFixo == null || nomeInsumoFixo.trim().isEmpty()) {
							        break;
							    }
							    nomeInsumoFixo = nomeInsumoFixo.trim();
							    boolean qtdValida = false;
							    while (!qtdValida) {
							        String qtdInput = Visualizacao.pedirDados("Digite a quantidade desse insumo:");
							        if (qtdInput == null) {
							            qtdValida = false;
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
							                qtdValida = true;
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
							    if (!qtdValida) {
							        break;
							    }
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
							    if (categoriaMaterialFixo == null) {
							        break;
							    }
							   
							    String tamanhoInput = Visualizacao.pedirDados("Digite o tamanho/especificação (ex: 2mm, 4,5kg, 400ml, 8mm x 40mm):");
							    if (tamanhoInput == null) {
							        break;
							    }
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
							    if (unidadeMedidaFixo == null) {
							        break;
							    }
							    String marcaInput = Visualizacao.pedirDados("Digite a marca do insumo:");
							    if (marcaInput == null) {
							        break;
							    }
							    marcaInsumoFixo = marcaInput.trim();
							    String aplicacaoInput = Visualizacao.pedirDados("Digite a aplicação/superfície (ex: Contrapiso, Alvenaria/Drywall):");
							    if (aplicacaoInput == null) {
							        break;
							    }
							    aplicacaoSuperficieFixo = aplicacaoInput.trim();
							    String rendimentoInput = Visualizacao.pedirDados("Digite o rendimento aproximado (ex: 20m²/rolo, 10m lineares/tubo):");
							    if (rendimentoInput == null) {
							        break;
							    }
							    rendimentoAproxFixo = rendimentoInput.trim();
							    boolean precoFixoValido = false;
							    while (!precoFixoValido) {
							        String precoInput = Visualizacao.pedirDados("Digite o preço unitário do insumo:");
							        if (precoInput == null) {
							            break;
							        }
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
							    if (!precoFixoValido) {
							        break;
							    }
							    boolean volumeFixoValido = false;
							    while (!volumeFixoValido) {
							        String volInput = JOptionPane.showInputDialog(frmTopdecor, "Digite o volume por caixa/embalagem (ex: 20.00 ou 0):");
							        if (volInput == null) {
							            break;
							        }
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
							    if (!volumeFixoValido) {
							        break;
							    }
							 // Depois alteramos EstoqueService.inserirEstoque(...) conforme você pedir no próximo prompt
							    EstoqueService.inserirEstoqueFixo(idInsumoFixo, nomeInsumoFixo, qtdInsumoFixo, categoriaMaterialFixo, tamanhoInput, unidadeMedidaFixo, marcaInput, aplicacaoSuperficieFixo, rendimentoAproxFixo, precoInsumoFixo, volumePorCaixaFixo);
							}else {
							nome = Visualizacao.pedirDados("Digite o nome do produto a ser adicionado:");
						    if (nome == null) break; // cancelou
						    qtd_fisica = 0;
						    boolean quantidadeValida = false;
						    while (!quantidadeValida) {
						        String qtdInput = JOptionPane.showInputDialog(frmTopdecor, "Digite a quantidade desse produto:");
						        if (qtdInput == null) {
						            quantidadeValida = false;
						            nome = null; // sinaliza cancelamento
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
						
						tipo = (String) JOptionPane.showInputDialog(frmTopdecor, "escolha o tipo de produto", "Tipos", JOptionPane.INFORMATION_MESSAGE, null, tipos, tipos[0]);
						String largura = Visualizacao.pedirDados("Digite a largura do produto em milimetros:");
						String altura = Visualizacao.pedirDados("Digite o altura do produto em milimetros:");
						String pecasPorcaixa = Visualizacao.pedirDados("Digite a quantidade de peças por caixa:");
						tamanho = largura + " X " + altura + " X " + pecasPorcaixa;
						volume = 0;
					    boolean volumeValido = false;
					    while (!volumeValido) {
					        String volInput = Visualizacao.pedirDados(
					           "Digite o volume do produto em metros quadrados (ex: 12.50):"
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
						marca = Visualizacao.pedirDados("Digite a marca do produto:");
						String[] encaixes = { "CLICK", "COLADO" };
						if(tipo.equals(tipos[0]) || tipo.equals(tipos[1])) {
						encaixe = (String) JOptionPane.showInputDialog(frmTopdecor, "escolha o tipo de encaixe:", "Encaixe", JOptionPane.INFORMATION_MESSAGE, null, encaixes, encaixes[0]);
						}	
						encaixe = "";
						preco = 0;
					    boolean precoValido = false;
					    while (!precoValido) {
					        String precoInput = Visualizacao.pedirDados("Digite o preço do produto:");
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
					    if (!precoValido) {
					    	break;
					    }	   
						// Chamando o método via GestorService
						EstoqueService.inserirEstoque(0, nome, qtd_fisica, tipo, tamanho, marca, encaixe, preco, volume);
				}
						break;
					case "selecionar produto":
					    String escolhaSel = (String) JOptionPane.showInputDialog(
					        frmTopdecor,
					        "Escolha o tipo de estoque para consultar:",
					        "Selecionar Produto",
					        JOptionPane.QUESTION_MESSAGE,
					        null,
					        tipoEstoque,
					        tipoEstoque[0]
					    );
					    if (escolhaSel == null) {
					        break;
					    }
					    if ("Físico".equals(escolhaSel)) {
					        EstoqueService.selecionarEstoqueFixo();
					    } else {
					        EstoqueService.selecionarEstoque(0, "", 0, "", "", "", "", 0.0, 0.0);
					    }
					    break;
						default:
						break;
				}
			}catch(NumberFormatException e5) {
				JOptionPane.showMessageDialog(null, "O ID digitado deve ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
			}
			}
          
       });
       frmTopdecor.getContentPane().add(btnEmEstoque);
       JButton btnSair = new JButton("Sair");
       btnSair.addActionListener(new ActionListener() {
           public void actionPerformed(ActionEvent e) {
               System.exit(0);
           }
       });
       btnSair.setFont(new Font("Tahoma", Font.BOLD, 12));
       btnSair.setBounds(443, 274, 102, 23);
       frmTopdecor.getContentPane().add(btnSair);
  
       infoEstoque.setEnabled(false);
       infoEstoque.setFocusable(false);
       infoEstoque.setBounds(394, 71, 125, 74);
       frmTopdecor.getContentPane().add(infoEstoque);
      
       JLabel lblNewLabel_1 = new JLabel("informações");
       lblNewLabel_1.setFont(new Font("Tahoma", Font.PLAIN, 19));
       lblNewLabel_1.setBounds(400, 39, 105, 29);
       frmTopdecor.getContentPane().add(lblNewLabel_1);
      
       JButton btnItemPedido = new JButton("Estoque reservado");
       btnItemPedido.addActionListener(new ActionListener() {
       	public void actionPerformed(ActionEvent e) {
       		EstoqueService.darBaixa();
       	}
       });
       btnItemPedido.setFont(new Font("Tahoma", Font.BOLD, 12));
       btnItemPedido.setBounds(211, 122, 143, 23);
       frmTopdecor.getContentPane().add(btnItemPedido);
   }
}
