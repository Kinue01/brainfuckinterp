// Generated from Brainfuck.g4 by ANTLR 4.13.2

    package io.github.kinue01.parser;

import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link BrainfuckParser}.
 */
public interface BrainfuckListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link BrainfuckParser#program}.
	 * @param ctx the parse tree
	 */
	void enterProgram(BrainfuckParser.ProgramContext ctx);
	/**
	 * Exit a parse tree produced by {@link BrainfuckParser#program}.
	 * @param ctx the parse tree
	 */
	void exitProgram(BrainfuckParser.ProgramContext ctx);
	/**
	 * Enter a parse tree produced by {@link BrainfuckParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterStatement(BrainfuckParser.StatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link BrainfuckParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitStatement(BrainfuckParser.StatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link BrainfuckParser#loop}.
	 * @param ctx the parse tree
	 */
	void enterLoop(BrainfuckParser.LoopContext ctx);
	/**
	 * Exit a parse tree produced by {@link BrainfuckParser#loop}.
	 * @param ctx the parse tree
	 */
	void exitLoop(BrainfuckParser.LoopContext ctx);
	/**
	 * Enter a parse tree produced by {@link BrainfuckParser#command}.
	 * @param ctx the parse tree
	 */
	void enterCommand(BrainfuckParser.CommandContext ctx);
	/**
	 * Exit a parse tree produced by {@link BrainfuckParser#command}.
	 * @param ctx the parse tree
	 */
	void exitCommand(BrainfuckParser.CommandContext ctx);
}