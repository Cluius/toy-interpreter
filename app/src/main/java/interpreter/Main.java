package interpreter;

import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import interpreter.view.ExitCommand;
import interpreter.view.RunExampleCommand;
import interpreter.view.TextMenu;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<IStmt> programs = List.of(
                Examples.EX1,
                Examples.EX2,
                Examples.EX3,
                Examples.EX4,
                Examples.EX5,
                Examples.EX6,
                Examples.EX7,
                Examples.EX8,
                Examples.EX9,
                Examples.EX10,
                Examples.EX11
        );

        TextMenu menu = new TextMenu();
        menu.addCommand(new ExitCommand("0", "exit"));
        for (int i = 0; i < programs.size(); i++) {
            int num = i + 1;
            IStmt stmt = programs.get(i);
            PrgState state = PrgState.of(stmt);
            var repo = new Repository(state, "log" + num + ".txt");
            var controller = new Controller(repo, true);
            menu.addCommand(new RunExampleCommand(String.valueOf(num), stmt.toString(), controller));
        }
        menu.show();
    }
}