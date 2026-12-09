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
import java.awt.Color;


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
        btnEmEstoque.setBounds(203, 71, 160, 23);
        btnEmEstoque.addActionListener(new ActionListener() {
        	
        	public void actionPerformed(ActionEvent e) {
				try {
				String[] alts = { "alterar produto", "selecionar produto"};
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
				String[] tipoEstoque = {"Fixo", "Rotativo"};
				String escolhaInsert;
				switch (alternativas) {
				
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


	                if ("Fixo".equals(escolhaAtz)) {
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


					    if ("Fixo".equals(escolhaSel)) {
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
        infoEstoque.setForeground(new Color(0, 0, 0));
    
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
        btnItemPedido.setBounds(203, 122, 160, 23);
        frmTopdecor.getContentPane().add(btnItemPedido);
    } 
} 



