package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

import java.util.Optional;

public record IfStmt(IExp exp, IStmt thenS, IStmt elseS) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue condVal = exp.eval(state.getSymTable(), state.getHeap());
        if (!(condVal instanceof BoolValue(boolean val))) {
            throw new StatementException("if condition " + exp + " is not a boolean");
        }
        state.getExeStack().push(val ? thenS : elseS);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "(if (" + exp + ") then (" + thenS + ") else (" + elseS + "))";
    }
}