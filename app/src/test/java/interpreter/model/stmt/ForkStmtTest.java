package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {
    @Test
    void forkCreatesChildWithCopyOfSymTableAndSharedStructures() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
        var body = new AssignStmt("v", new ValueExp(new IntValue(32)));
        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getOut(), child.getOut());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertNotSame(parent.getSymTable(), child.getSymTable());

        child.oneStep();
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));
    }

    @Test
    void prgStateTracksCompletionAndThrowsOnEmptyOneStep() {
        PrgState empty = PrgState.of(null);
        assertFalse(empty.isNotCompleted());
        assertThrows(StatementException.class, empty::oneStep);

        PrgState running = PrgState.of(new NopStmt());
        assertTrue(running.isNotCompleted());
        assertNotEquals(empty.getId(), running.getId());
    }

    @Test
    void normalStatementsReturnEmptyOptional() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        assertEquals(Optional.empty(), new NopStmt().execute(state));
        assertEquals(Optional.empty(), new VarDeclStmt("x", new IntType()).execute(state));
    }
}