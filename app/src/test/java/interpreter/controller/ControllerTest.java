package interpreter.controller;

import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws Exception {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        return state;
    }

    @Test
    void oneStepOnEmptyStackThrows() {
        PrgState empty = PrgState.of(null);
        assertThrows(StatementException.class, empty::oneStep);
    }

    @Test
    void example1PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX1);
        assertEquals(List.of(new IntValue(2)), state.getOut().toList());
    }

    @Test
    void example2PrintsEighteen() throws Exception {
        PrgState state = run(Examples.EX2);
        assertEquals(List.of(new IntValue(18)), state.getOut().toList());
    }

    @Test
    void example3PrintsTwo() throws Exception {
        PrgState state = run(Examples.EX3);
        assertEquals(List.of(new IntValue(2)), state.getOut().toList());
    }

    @Test
    void example5PrintsRelationalBooleans() throws Exception {
        PrgState state = run(Examples.EX5);
        assertEquals(List.of(new BoolValue(true), new BoolValue(false)), state.getOut().toList());
    }

    @Test
    void example6PrintsReferenceValues() throws Exception {
        PrgState state = run(Examples.EX6);
        assertEquals(List.of(
                new RefValue(1, new IntType()),
                new RefValue(2, new RefType(new IntType()))
        ), state.getOut().toList());
    }

    @Test
    void example7ReadsNestedHeapReferences() throws Exception {
        PrgState state = run(Examples.EX7);
        assertEquals(List.of(new IntValue(20), new IntValue(25)), state.getOut().toList());
    }

    @Test
    void example8WritesToHeapAndReadsUpdatedValue() throws Exception {
        PrgState state = run(Examples.EX8);
        assertEquals(List.of(new IntValue(20), new IntValue(35)), state.getOut().toList());
        assertEquals(new IntValue(30), state.getHeap().get(1));
    }

    @Test
    void example9KeepsTransitivelyReachableLocationWithSafeGC() throws Exception {
        PrgState state = run(Examples.EX9);
        assertEquals(List.of(new IntValue(20)), state.getOut().toList());
        assertTrue(state.getHeap().isDefined(1));
        assertTrue(state.getHeap().isDefined(2));
        assertTrue(state.getHeap().isDefined(3));
    }

    @Test
    void example10CountsDownWithWhileLoop() throws Exception {
        PrgState state = run(Examples.EX10);
        assertEquals(List.of(
                new IntValue(4),
                new IntValue(3),
                new IntValue(2),
                new IntValue(1),
                new IntValue(0)
        ), state.getOut().toList());
    }

    @Test
    void example11RunsConcurrentlyAndProducesExpectedHeapAndOutput() throws Exception {
        PrgState state = run(Examples.EX11);
        assertEquals(new IntValue(30), state.getHeap().get(1));
        var out = state.getOut().toList();
        assertEquals(4, out.size());
        assertTrue(out.contains(new IntValue(10)));
        assertTrue(out.contains(new IntValue(32)));
        assertEquals(2, out.stream().filter(v -> v.equals(new IntValue(30))).count());
    }

    @Test
    void removeCompletedPrgFiltersOutEmptyStacks() {
        PrgState running = PrgState.of(new NopStmt());
        PrgState done = PrgState.of(null);
        Controller c = new Controller(new Repository(running, dir.resolve("log.txt").toString()), false);
        assertEquals(List.of(running), c.removeCompletedPrg(List.of(running, done)));
    }
}