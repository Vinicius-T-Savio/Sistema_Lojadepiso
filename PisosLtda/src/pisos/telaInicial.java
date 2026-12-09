package main;
import java.awt.EventQueue;
import javax.swing.*;
import java.util.Random;
import java.sql.*;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import connection.Banco;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import view.TelaCadastro;
import view.TelaLogin;
import java.awt.Font;
public class TelaInicial {
		private JFrame frmTopdecor;
		private TelaCadastro cad;
		private ImageIcon imageIcon1;
		private JLabel lblBemVindoA;
		/**
		 * Launch the application.
		 */
		public static void main(String[] args) {
			EventQueue.invokeLater(new Runnable() {
				public void run() {
					try {
						TelaInicial window = new TelaInicial();
						window.frmTopdecor.setVisible(true);
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			});
		}
		/**
		 * Create the application.
		 */
		public TelaInicial() {
			initialize();
		}
		/**
		 * Initialize the contents of the frame.
		 */
		private void initialize() {
			frmTopdecor = new JFrame();
			frmTopdecor.setResizable(false);
			frmTopdecor.setBounds(100, 100, 569, 344);
			frmTopdecor.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			frmTopdecor.getContentPane().setLayout(null);
			
			JToolBar toolBar = new JToolBar();
			toolBar.setBounds(92, 22, 369, 26);
			frmTopdecor.getContentPane().add(toolBar);
			
			lblBemVindoA = new JLabel("Bem vindo a Empresa\r\n TopDecor");
			lblBemVindoA.setFont(new Font("Tahoma", Font.PLAIN, 23));
			lblBemVindoA.setBounds(101, 87, 385, 100);
			frmTopdecor.getContentPane().add(lblBemVindoA);
			
			JButton btnEntrar = new JButton("Entrar");
			btnEntrar.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					TelaLogin log = new TelaLogin(frmTopdecor);
					log.getFrame().setVisible(true);
				}
			});
			toolBar.add(btnEntrar);
			
			JButton btnCadastro = new JButton("Cadastrar-se");
			btnCadastro.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					TelaCadastro cad = new TelaCadastro();
					cad.getFrame().setVisible(true);
				}
			});
			toolBar.add(btnCadastro);
			
			JButton btnSair = new JButton("Sair");
			btnSair.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent e) {
					System.exit(0);
				}
			});
			toolBar.add(btnSair);
		}
		
	}
