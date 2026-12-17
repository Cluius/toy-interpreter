package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.io.IOException;
import java.util.Optional;

public record ReadFileStmt(IExp exp, String varName) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if (!symTable.isDefined(varName) || !symTable.lookup(varName).getType().equals(new IntType())) {
            throw new StatementException("readFile: " + varName + " is not declared as int");
        }
        IValue val = exp.eval(symTable, state.getHeap());
        if (!(val instanceof StringValue sv)) {
            throw new StatementException("readFile: " + exp + " is not a string");
        }
        var fileTable = state.getFileTable();
        if (!fileTable.isDefined(sv)) {
            throw new StatementException("readFile: file " + sv.val() + " is not open");
        }
        try {
            String line = fileTable.lookup(sv).readLine();
            int number = (line == null) ? 0 : Integer.parseInt(line.trim());
            symTable.update(varName, new IntValue(number));
        } catch (IOException | NumberFormatException e) {
            throw new StatementException("readFile: error reading " + sv.val() + ": " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "readFile(" + exp + ", " + varName + ")";
    }
}