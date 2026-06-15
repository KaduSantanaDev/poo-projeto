package br.edu.biblioteca.ui;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

public class MainFrame extends JFrame {

    public MainFrame() {
        super("Sistema de Biblioteca");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 640);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Leitores",     new LeitorPanel());
        tabs.addTab("Funcionários", new FuncionarioPanel());
        tabs.addTab("Obras",        new ObraPanel());
        tabs.addTab("Cópias",       new CopiaPanel());
        tabs.addTab("Empréstimos",  new EmprestimoPanel());
        tabs.addTab("Reservas",     new ReservaPanel());

        getContentPane().add(tabs, BorderLayout.CENTER);
    }
}
