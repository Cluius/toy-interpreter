package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.IOException;
import java.util.Optional;

public record CloseRFileStmt(IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue val = exp.eval(state.getSymTable(), state.getHeap());
        if (!(val instanceof StringValue sv)) {
            throw new StatementException("closeRFile: " + exp + " is not a string");
        }
        var fileTable = state.getFileTable();
        if (!fileTable.isDefined(sv)) {
            throw new StatementException("closeRFile: file " + sv.val() + " is not open");
        }
        try {
            fileTable.lookup(sv).close();
            fileTable.remove(sv);
        } catch (IOException e) {
            throw new StatementException("closeRFile: error closing " + sv.val() + ": " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "closeRFile(" + exp + ")";
    }
}