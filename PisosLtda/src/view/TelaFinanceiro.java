package view;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import service.FinanceiroService;
public class TelaFinanceiro {
	private JFrame frmTopdecor;
   private static FinanceiroService financeiroServ = new FinanceiroService();
	JTextArea infoFinanceiro = new JTextArea();
	public JFrame getFrame() {
		return this.frmTopdecor;
	}
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TelaFinanceiro window = new TelaFinanceiro();
					window.frmTopdecor.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}
	public TelaFinanceiro() {
		initialize();
	}
	private void initialize() {
		frmTopdecor = new JFrame();
		frmTopdecor.setResizable(false);
		frmTopdecor.setBounds(100, 100, 569, 344);
		frmTopdecor.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frmTopdecor.getContentPane().setLayout(null);
		JLabel lblFinanceiro = new JLabel("Financeiro");
		lblFinanceiro.setHorizontalAlignment(SwingConstants.CENTER);
		lblFinanceiro.setFont(new Font("Tahoma", Font.BOLD | Font.ITALIC, 18));
		lblFinanceiro.setBounds(226, 24, 102, 22);
		frmTopdecor.getContentPane().add(lblFinanceiro);
		JButton btnAnalisarPedidos = new JButton("Analisar pedidos");
		btnAnalisarPedidos.setFont(new Font("Tahoma", Font.BOLD, 12));
		btnAnalisarPedidos.setBounds(195, 90, 163, 23);
		btnAnalisarPedidos.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					financeiroServ.aprovarPedido();
					
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(frmTopdecor, "Erro: O ID do pedido precisa ser um número inteiro válido.", "Erro de Formato", JOptionPane.ERROR_MESSAGE);
				}
			}
		});
		frmTopdecor.getContentPane().add(btnAnalisarPedidos);
		JButton btnSair = new JButton("Sair");
		btnSair.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				System.exit(0);
			}
		});
		btnSair.setFont(new Font("Tahoma", Font.BOLD, 12));
		btnSair.setBounds(443, 274, 102, 23);
		frmTopdecor.getContentPane().add(btnSair);
		infoFinanceiro.setColumns(20);
		infoFinanceiro.setRows(20);
		infoFinanceiro.setEditable(false);
		infoFinanceiro.setFocusable(false);
		infoFinanceiro.setBounds(394, 74, 125, 74);
		frmTopdecor.getContentPane().add(infoFinanceiro);
		
		JLabel lblNewLabel = new JLabel("Informações");
		lblNewLabel.setFont(new Font("Tahoma", Font.PLAIN, 19));
		lblNewLabel.setBounds(400, 45, 108, 29);
		frmTopdecor.getContentPane().add(lblNewLabel);
	}
}
