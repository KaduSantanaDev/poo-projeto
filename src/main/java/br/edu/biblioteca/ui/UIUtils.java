package br.edu.biblioteca.ui;

import br.edu.biblioteca.exception.DAOException;
import br.edu.biblioteca.exception.RegraNegocioException;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class UIUtils {

    private UIUtils() {}

    public static void mostrarErro(Component pai, String titulo, Throwable t) {
        String detalhe = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
        JOptionPane.showMessageDialog(pai, detalhe, titulo, JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarInfo(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String mensagem) {
        return JOptionPane.showConfirmDialog(pai, mensagem, "Confirmação",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static boolean executar(Component pai, String tituloErro, AcaoComExcecao acao) {
        try {
            acao.executar();
            return true;
        } catch (RegraNegocioException e) {
            JOptionPane.showMessageDialog(pai, e.getMessage(),
                    "Regra de negócio", JOptionPane.WARNING_MESSAGE);
        } catch (DAOException e) {
            mostrarErro(pai, tituloErro, e);
        } catch (Exception e) {
            mostrarErro(pai, tituloErro, e);
        }
        return false;
    }

    public static LocalDate parseData(String texto, String nomeCampo) throws RegraNegocioException {
        if (texto == null || texto.isBlank()) {
            throw new RegraNegocioException("Informe " + nomeCampo + " (formato yyyy-MM-dd).");
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException ex) {
            throw new RegraNegocioException(
                    "Data inválida em " + nomeCampo + ": use o formato yyyy-MM-dd.");
        }
    }

    public static String obrigatorio(String valor, String campo) throws RegraNegocioException {
        if (valor == null || valor.isBlank())
            throw new RegraNegocioException("Campo obrigatório: " + campo);
        return valor.trim();
    }

    @FunctionalInterface
    public interface AcaoComExcecao {
        void executar() throws Exception;
    }
}
