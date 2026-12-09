package service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Random;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.swing.JOptionPane;

import connection.Banco;

public class UsuarioService {
    static UsuarioService userPrt = new UsuarioService();
    static int id = 0;
    private static Banco post = new Banco();

    private static final int ITERACOES = 65536;
    private static final int TAMANHO_CHAVE_BITS = 256;
    private static final int TAMANHO_SALT_BYTES = 16;

    public static String gerarHashSenha(String senhaPura) {
        if (senhaPura == null) {
            throw new IllegalArgumentException("A senha não pode ser nula.");
        }
        byte[] salt = new byte[TAMANHO_SALT_BYTES];
        new SecureRandom().nextBytes(salt);

        byte[] hash = calcularPbkdf2(senhaPura.toCharArray(), salt, ITERACOES, TAMANHO_CHAVE_BITS);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificarSenha(String senhaDigitada, String armazenado) {
        if (senhaDigitada == null || armazenado == null || !armazenado.contains(":")) {
            return false;
        }
        String[] partes = armazenado.split(":", 2);
        byte[] salt = Base64.getDecoder().decode(partes[0]);
        byte[] hashEsperado = Base64.getDecoder().decode(partes[1]);
        byte[] hashDigitado = calcularPbkdf2(senhaDigitada.toCharArray(), salt, ITERACOES, hashEsperado.length * 8);
        return MessageDigest.isEqual(hashEsperado, hashDigitado);
    }

    private static byte[] calcularPbkdf2(char[] senha, byte[] salt, int iteracoes, int tamanhoBits) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha, salt, iteracoes, tamanhoBits);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Erro ao processar hash da senha", e);
        }
    }

    public static boolean loginUser(String nomeUser, String senhaUser, String cargo) {
        String sql = "SELECT nome, senha, cargo FROM usuario WHERE nome = ? AND cargo = ?";

        if (post.conC() && post.con != null) {
            try (PreparedStatement ps = post.con.prepareStatement(sql)) {
                ps.setString(1, (nomeUser != null) ? nomeUser.trim() : "");
                ps.setString(2, cargo);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String senhaArmazenada = rs.getString("senha");
                        if (verificarSenha(senhaUser, senhaArmazenada)) {
                            JOptionPane.showMessageDialog(
                                null,
                                "Olá " + rs.getString("nome") + "!\nAutenticado como: [" + rs.getString("cargo").toUpperCase() + "]"
                            );
                            return true;
                        }
                    }
                    JOptionPane.showMessageDialog(
                        null,
                        "Usuário, senha ou cargo inválidos.",
                        "Falha no Login",
                        JOptionPane.WARNING_MESSAGE
                    );
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Erro na autenticação!", "Erro", JOptionPane.ERROR_MESSAGE);
            } finally {
                try { if (post.con != null) post.con.close(); } catch (SQLException ignored) {}
            }
        } else {
            JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco de dados.", "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    public static boolean usuarioExiste(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return false;
        }

        if (post != null && post.conC() && post.con != null) {
            String sql = "SELECT 1 FROM usuario WHERE LOWER(TRIM(nome)) = LOWER(TRIM(?)) LIMIT 1";
            try (PreparedStatement ps = post.con.prepareStatement(sql)) {
                ps.setString(1, nome.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(
                    null,
                    "Erro ao verificar nome de usuário no banco: ",
                    "Erro SQL",
                    JOptionPane.ERROR_MESSAGE
                );
                return true;
            }
        } else {
            JOptionPane.showMessageDialog(
                null,
                "Erro crítico: Conexão com o banco de dados indisponível.",
                "Falha de Conexão",
                JOptionPane.ERROR_MESSAGE
            );
            return true;
        }
    }

    public static boolean cadastrarUsuario(String nome, String senha, String cargo) {
        String nomeLimpo = (nome != null) ? nome.trim() : "";

        if (post != null && post.conC() && post.con != null) {
            if (usuarioExiste(nomeLimpo)) {
                JOptionPane.showMessageDialog(
                    null,
                    "Já existe um usuário cadastrado com o nome \"" + nomeLimpo + "\". Escolha outro nome.",
                    "Usuário já existe",
                    JOptionPane.WARNING_MESSAGE
                );
                return false;
            }

            int idUtil = userPrt.gerarId("usuario");
            if (idUtil <= 0) {
                return false;
            }

            String senhaHash = gerarHashSenha(senha);
            String sql = "INSERT INTO usuario(id_user, nome, senha, cargo) VALUES(?,?,?,?)";

            try (PreparedStatement ps = post.con.prepareStatement(sql)) {
                ps.setInt(1, idUtil);
                ps.setString(2, nomeLimpo);
                ps.setString(3, senhaHash);
                ps.setString(4, cargo);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(null, "Usuário cadastrado com sucesso! ID gerado: " + idUtil);
                return true;
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(
                    null,
                    "Erro ao cadastrar usuário no banco: ",
                    "Erro SQL",
                    JOptionPane.ERROR_MESSAGE
                );
                return false;
            }
        } else {
            JOptionPane.showMessageDialog(
                null,
                "Erro crítico: Conexão com o banco de dados indisponível.",
                "Falha de Conexão",
                JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    public static int buscarIdFunc(String nome, String cargo) {
        String encCargo = "id_" + cargo;
        String sql = "SELECT " + encCargo + " FROM " + cargo + " WHERE nome = ?";

        if (post.conC() && post.con != null) {
            try (PreparedStatement ps = post.con.prepareStatement(sql)) {
                ps.setString(1, nome);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        id = rs.getInt(encCargo);
                    } else {
                        JOptionPane.showMessageDialog(null, "ERRO!\nrs.next() é falso");
                    }
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Erro na autenticação: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            } finally {
                try { if (post.con != null) post.con.close(); } catch (SQLException ignored) {}
            }
        } else {
            JOptionPane.showMessageDialog(null, "Não foi possível conectar ao banco de dados.", "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
        }
        return id;
    }

    public static int gerarId(String nomeTabela) {
        Random rd = new Random();
        int id = rd.nextInt(8999) + 1;

        String colunaId;
        switch (nomeTabela) {
            case "agendamento":
                colunaId = "id_agendamento";
                break;
            case "orcamento":
                colunaId = "id_orcamento";
                break;
            case "pedido":
                colunaId = "id_pedido";
                break;
            case "cliente":
                colunaId = "id_cliente";
                break;
            case "usuario":
                colunaId = "id_user";
                break;	
            case "produto_rotativo":
                colunaId = "id_estoque";
            break;
            case "produto_fixo":
                colunaId = "id_insumo";
            break;
            default:
                return id;
        }

        String sql = "SELECT 1 FROM " + nomeTabela + " WHERE " + colunaId + " = ?";

        try {
            if (!post.conC()) {
                JOptionPane.showMessageDialog(null, "Sem conexão com o banco ao gerar ID para " + nomeTabela + ".");
                return -1;
            }

            boolean existe = true;
            int tentativas = 0;
            int maxTentativas = 10000;

            while (existe && tentativas < maxTentativas) {
                tentativas++;
                try (PreparedStatement ps = post.con.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            id = rd.nextInt(8999) + 1;
                        } else {
                            existe = false;
                        }
                    }
                }
            }

            if (existe) {
                JOptionPane.showMessageDialog(null, "Não foi possível gerar um ID livre para " + nomeTabela + ".");
                return -1;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro na tabela " + nomeTabela);
            return -1;
        }

        return id;
    }
}

