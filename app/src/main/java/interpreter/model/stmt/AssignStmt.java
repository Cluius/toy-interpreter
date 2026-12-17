package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;

import java.util.Optional;

public record AssignStmt(String id, IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if (!symTable.isDefined(id)) {
            throw new StatementException("variable " + id + " is not declared");
        }
        IValue val = exp.eval(symTable, state.getHeap());
        var expectedType = symTable.lookup(id).getType();
        if (!val.getType().equals(expectedType)) {
            throw new StatementException("cannot assign " + val.getType() + " to " + id + " of type " + expectedType);
        }
        symTable.update(id, val);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return id + " = " + exp;
    }
}