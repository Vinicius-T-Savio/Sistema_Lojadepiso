package view;


import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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


public class TelaCadastro {


	public JFrame getFrame() {
		return this.frame;
	}


	private JFrame frame;
	private JTextField textField;
	private JPasswordField campoSenha;


	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TelaCadastro window = new TelaCadastro();
					window.frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}


	public TelaCadastro() {
		initialize();
	}


	private void initialize() {
		frame = new JFrame();
		frame.setResizable(false);
		frame.setBounds(100, 100, 450, 300);
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.getContentPane().setLayout(null);


		JLabel lblCadastro = new JLabel("Cadastro");
		lblCadastro.setHorizontalAlignment(SwingConstants.CENTER);
		lblCadastro.setFont(new Font("Tahoma", Font.BOLD | Font.ITALIC, 18));
		lblCadastro.setBounds(151, 11, 102, 22);
		frame.getContentPane().add(lblCadastro);


		JComboBox<String> comboBoxCargo = new JComboBox<>();
		comboBoxCargo.setModel(new DefaultComboBoxModel<>(new String[] { "vendedor", "estoquista", "financeiro", "gestor" }));
		comboBoxCargo.setBounds(103, 75, 208, 22);
		frame.getContentPane().add(comboBoxCargo);


		JLabel lblNewLabel = new JLabel("Selecione seu cargo:");
		lblNewLabel.setFont(new Font("Tahoma", Font.BOLD, 12));
		lblNewLabel.setBounds(103, 50, 150, 14);
		frame.getContentPane().add(lblNewLabel);


		textField = new JTextField();
		textField.setColumns(10);
		textField.setBounds(103, 135, 208, 20);
		frame.getContentPane().add(textField);


		JLabel lblNomeDeUsurio = new JLabel("Nome de usuário:");
		lblNomeDeUsurio.setFont(new Font("Tahoma", Font.BOLD, 12));
		lblNomeDeUsurio.setBounds(103, 110, 150, 14);
		frame.getContentPane().add(lblNomeDeUsurio);


		campoSenha = new JPasswordField();
		campoSenha.setEchoChar('*');
		campoSenha.setBounds(103, 192, 208, 18);
		frame.getContentPane().add(campoSenha);


		JToggleButton mostrar = new JToggleButton("ver");
		mostrar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				campoSenha.setEchoChar(mostrar.isSelected() ? (char) 0 : '*');
			}
		});
		mostrar.setBounds(312, 191, 69, 20);
		frame.getContentPane().add(mostrar);


		JLabel lblDigiteUmaSenha = new JLabel("Digite uma senha:");
		lblDigiteUmaSenha.setFont(new Font("Tahoma", Font.BOLD, 12));
		lblDigiteUmaSenha.setBounds(103, 168, 150, 14);
		frame.getContentPane().add(lblDigiteUmaSenha);


		JButton btnCadastrar = new JButton("Cadastrar");
		btnCadastrar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					String nome = textField.getText().trim();
					char[] senhaChars = campoSenha.getPassword();
					String senha = new String(senhaChars);
					java.util.Arrays.fill(senhaChars, '\0');


					Object itemCargo = comboBoxCargo.getSelectedItem();
					String cargo = (itemCargo != null) ? itemCargo.toString() : "";


					if (!nome.isEmpty() && !senha.trim().isEmpty()) {
						Pattern tipagem = Pattern.compile("\\d+");
						Matcher conversor = tipagem.matcher(nome);
						if (conversor.find()) {
							JOptionPane.showMessageDialog(
								frame,
								"Não insira números no nome de seu usuário",
								"Números no nome",
								JOptionPane.INFORMATION_MESSAGE
							);
							return;
						}


						boolean cadastrou = UsuarioService.cadastrarUsuario(nome, senha, cargo);
						if (cadastrou) {
							frame.dispose();
						}
					} else {
						JOptionPane.showMessageDialog(
							frame,
							"Campo nome e/ou senha não preenchidos,\n favor preenchê-lo(s)",
							"Campo(s) vazio(s)",
							JOptionPane.INFORMATION_MESSAGE
						);
					}
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(
						frame,
						"Erro ao cadastrar usuário: " + ex.getMessage(),
						"Erro",
						JOptionPane.ERROR_MESSAGE
					);
				}
			}
		});
		btnCadastrar.setFont(new Font("Tahoma", Font.BOLD, 14));
		btnCadastrar.setBounds(143, 224, 128, 23);
		frame.getContentPane().add(btnCadastrar);
	}
}

