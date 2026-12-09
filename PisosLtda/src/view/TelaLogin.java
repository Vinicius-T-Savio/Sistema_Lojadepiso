package view;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import service.UsuarioService;
public class TelaLogin {
	public JFrame getFrame() {
		return this.frame;
	}
	private JFrame frame;
	private JTextField textField;
	private JPasswordField campoSenha;
	private static JFrame frmTopdecor;
	private static TelaVendas telaVendas;
	private static TelaFinanceiro telaFinanceiro;
	private static TelaGestor telaGestor;
	private static TelaEstoque telaEstoque;
	private static int idFunc = 0;
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TelaLogin window = new TelaLogin(frmTopdecor);
					window.frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}
	public TelaLogin(JFrame frmTopdecor) {
		TelaLogin.frmTopdecor = frmTopdecor;
		initialize();
	}
	private void initialize() {
		frame = new JFrame();
		frame.setResizable(false);
		frame.setBounds(100, 100, 450, 300);
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		JLabel lblNewLabel = new JLabel("Login");
		lblNewLabel.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel.setFont(new Font("Tahoma", Font.BOLD | Font.ITALIC, 22));
		lblNewLabel.setBounds(150, 11, 128, 41);
		frame.getContentPane().add(lblNewLabel);
		JLabel lblNewLabel_1 = new JLabel("Usuário");
		lblNewLabel_1.setFont(new Font("Tahoma", Font.BOLD, 12));
		lblNewLabel_1.setBounds(116, 96, 58, 20);
		frame.getContentPane().add(lblNewLabel_1);
		textField = new JTextField();
		textField.setBounds(116, 117, 208, 20);
		frame.getContentPane().add(textField);
		textField.setColumns(10);
		JLabel lblNewLabel_2 = new JLabel("Senha");
		lblNewLabel_2.setFont(new Font("Tahoma", Font.BOLD, 12));
		lblNewLabel_2.setBounds(116, 148, 58, 20);
		frame.getContentPane().add(lblNewLabel_2);
		campoSenha = new JPasswordField();
		campoSenha.setEchoChar('*');
		campoSenha.setBounds(116, 168, 208, 20);
		frame.getContentPane().add(campoSenha);
		JToggleButton mostrar = new JToggleButton("ver");
		mostrar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				campoSenha.setEchoChar(mostrar.isSelected() ? (char) 0 : '*');
			}
		});
		mostrar.setBounds(332, 168, 69, 20);
		frame.getContentPane().add(mostrar);
		JComboBox<String> comboBoxCargo = new JComboBox<>();
		comboBoxCargo.setModel(new DefaultComboBoxModel<>(new String[] { "vendedor", "estoquista", "financeiro", "gestor" }));
		comboBoxCargo.setBounds(116, 63, 208, 22);
		frame.getContentPane().add(comboBoxCargo);
		JButton btnEntrar = new JButton("Entrar");
		btnEntrar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					String usuario = textField.getText().trim();
					char[] senhaChars = campoSenha.getPassword();
					String senha = new String(senhaChars);
					Arrays.fill(senhaChars, '\0');
					Object itemCargo = comboBoxCargo.getSelectedItem();
					String cargo = (itemCargo != null) ? itemCargo.toString() : "";
					if (usuario.isEmpty() || senha.trim().isEmpty()) {
						JOptionPane.showMessageDialog(
							frame,
							"Campo nome e/ou senha não preenchidos\nfavor preenchê-los!",
							"Campo(s) vazio(s)",
							JOptionPane.INFORMATION_MESSAGE
						);
						return;
					}
					Pattern tipagem = Pattern.compile("\\d+");
					Matcher conversor = tipagem.matcher(usuario);
					if (conversor.find()) {
						JOptionPane.showMessageDialog(
							frame,
							"Não insira números no nome de seu usuário",
							"Números no nome",
							JOptionPane.INFORMATION_MESSAGE
						);
						return;
					}
					if (UsuarioService.loginUser(usuario, senha, cargo)) {
						switch (cargo) {
							case "vendedor":
								idFunc = UsuarioService.buscarIdFunc(usuario, cargo);
								telaVendas = new TelaVendas();
								telaVendas.infoVendedor.setText("Nome: " + usuario + "\nId: " + idFunc);
								telaVendas.getFrame().setVisible(true);
								break;
							case "estoquista":
								idFunc = UsuarioService.buscarIdFunc(usuario, cargo);
								telaEstoque = new TelaEstoque();
								telaEstoque.infoEstoque.setText("Nome: " + usuario + "\nId: " + idFunc);
								telaEstoque.getFrame().setVisible(true);
								break;
							case "financeiro":
								idFunc = UsuarioService.buscarIdFunc(usuario, cargo);
								telaFinanceiro = new TelaFinanceiro();
								telaFinanceiro.getFrame().setVisible(true);
								telaFinanceiro.infoFinanceiro.setText("Nome: " + usuario + "\nId: " + idFunc);
								break;
							case "gestor":
								idFunc = UsuarioService.buscarIdFunc(usuario, cargo);
								telaGestor = new TelaGestor();
								telaGestor.infoGestor.setText("Nome: " + usuario + "\nId: " + idFunc);
								telaGestor.getFrame().setVisible(true);
								break;
							default:
								System.out.println("Nenhum cargo válido escolhido.");
								return;
						}
						if (frmTopdecor != null) {
							frmTopdecor.dispose();
						}
						frame.dispose();
					}
				} catch (Exception ex) {
					ex.printStackTrace();
					JOptionPane.showMessageDialog(
						frame,
						"Erro na conexão com o banco: " + ex.getMessage(),
						"Erro Crítico",
						JOptionPane.ERROR_MESSAGE
					);
				}
			}
		});
		btnEntrar.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnEntrar.setBounds(150, 199, 128, 23);
		frame.getContentPane().add(btnEntrar);
		JLabel lblNewLabel_1_1 = new JLabel("Cargo");
		lblNewLabel_1_1.setFont(new Font("Tahoma", Font.BOLD, 12));
		lblNewLabel_1_1.setBounds(116, 46, 58, 20);
		frame.getContentPane().add(lblNewLabel_1_1);
	}
}
