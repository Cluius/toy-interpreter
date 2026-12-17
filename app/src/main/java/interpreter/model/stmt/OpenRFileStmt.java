package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Optional;

public record OpenRFileStmt(IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue val = exp.eval(state.getSymTable(), state.getHeap());
        if (!(val instanceof StringValue sv)) {
            throw new StatementException("openRFile: " + exp + " is not a string");
        }
        var fileTable = state.getFileTable();
        if (fileTable.isDefined(sv)) {
            throw new StatementException("openRFile: file " + sv.val() + " is already open");
        }
        try {
            var reader = new BufferedReader(new FileReader(sv.val()));
            fileTable.put(sv, reader);
        } catch (IOException e) {
            throw new StatementException("openRFile: cannot open " + sv.val() + ": " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "openRFile(" + exp + ")";
    }
}