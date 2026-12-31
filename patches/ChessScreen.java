package br.com.solmorrendo.client;

import br.com.solmorrendo.chess.ChessEngine;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ChessScreen extends Screen {
    private final boolean animalOpponent;
    private final String opponentName;
    private ChessEngine.Position position = ChessEngine.Position.initial();
    private final List<ChessEngine.Position> history = new ArrayList<>();
    private int selected = -1;
    private int boardX, boardY, boardSize, cellSize;

    public ChessScreen(String opponentName, boolean animalOpponent) {
        super(Component.literal("Xadrez do inverno"));
        this.opponentName = opponentName;
        this.animalOpponent = animalOpponent;
        history.add(position);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        boardSize = Math.min(360, Math.min(this.width - 34, this.height - 108));
        boardSize = Math.max(224, boardSize);
        cellSize = boardSize / 8;
        boardSize = cellSize * 8;
        boardX = (this.width - boardSize) / 2;
        boardY = (this.height - boardSize) / 2 + 10;

        String heading = animalOpponent ? "Partida contra: " + opponentName : "Treino solo — jogue pelos dois lados";
        graphics.drawCenteredString(this.font, Component.literal(heading), this.width / 2, 14, 0xFFFFFF);
        graphics.drawCenteredString(this.font, Component.literal(ChessEngine.status(position)), this.width / 2, 29, 0xE8E8E8);

        List<ChessEngine.Move> legal = ChessEngine.legalMoves(position);
        for (int square = 0; square < 64; square++) {
            final int targetSquare = square;
            int file = square & 7, rank = square >> 3;
            int x = boardX + file * cellSize, y = boardY + rank * cellSize;
            boolean light = ((file + rank) & 1) == 0;
            graphics.fill(x, y, x + cellSize, y + cellSize, light ? 0xFFE5D2AE : 0xFF79543C);
            if (square == selected) graphics.fill(x, y, x + cellSize, y + cellSize, 0x887DDC55);
            if (selected >= 0 && legal.stream().anyMatch(m -> m.from() == selected && m.to() == targetSquare)) {
                graphics.fill(x + cellSize / 2 - 4, y + cellSize / 2 - 4,
                        x + cellSize / 2 + 4, y + cellSize / 2 + 4, 0xCC1D6B37);
            }
            char piece = position.at(square);
            if (piece != '.') {
                boolean white = ChessEngine.isWhite(piece);
                String label = switch (Character.toLowerCase(piece)) {
                    case 'k' -> "K"; case 'q' -> "Q"; case 'r' -> "R";
                    case 'b' -> "B"; case 'n' -> "N"; default -> "P";
                };
                int color = white ? 0xFFF9F5E9 : 0xFF171717;
                graphics.drawCenteredString(this.font, Component.literal(label), x + cellSize / 2,
                        y + cellSize / 2 - 4, color);
                graphics.fill(x + cellSize / 2 - 8, y + cellSize / 2 + 8,
                        x + cellSize / 2 + 8, y + cellSize / 2 + 10, white ? 0xFF4D4D4D : 0xFFCCCCCC);
            }
        }

        graphics.drawCenteredString(this.font,
                Component.literal("Clique em uma peça e depois na casa de destino.  U: desfazer  |  R: reiniciar  |  ESC: sair"),
                this.width / 2, boardY + boardSize + 8, 0xDDDDDD);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        if (animalOpponent && !position.whiteToMove) return true;
        if (mouseX < boardX || mouseY < boardY || mouseX >= boardX + boardSize || mouseY >= boardY + boardSize) {
            selected = -1;
            return true;
        }
        int file = (int) ((mouseX - boardX) / cellSize);
        int rank = (int) ((mouseY - boardY) / cellSize);
        int target = rank * 8 + file;
        List<ChessEngine.Move> legal = ChessEngine.legalMoves(position);
        if (selected >= 0) {
            ChessEngine.Move chosen = legal.stream().filter(m -> m.from() == selected && m.to() == target)
                    .findFirst().orElse(null);
            if (chosen != null) {
                makeMove(chosen);
                selected = -1;
                if (animalOpponent && !position.whiteToMove && !ChessEngine.legalMoves(position).isEmpty()) {
                    ChessEngine.Move reply = ChessEngine.chooseComputerMove(position);
                    if (reply != null) makeMove(reply);
                }
                return true;
            }
        }
        char clicked = position.at(target);
        if (clicked != '.' && ChessEngine.isWhite(clicked) == position.whiteToMove) selected = target;
        else selected = -1;
        return true;
    }

    private void makeMove(ChessEngine.Move move) {
        position = ChessEngine.apply(position, move);
        history.add(position);
    }

    private void undo() {
        if (history.size() <= 1) return;
        history.remove(history.size() - 1);
        if (animalOpponent && history.size() > 1 && !history.get(history.size() - 1).whiteToMove) {
            history.remove(history.size() - 1);
        }
        position = history.get(history.size() - 1);
        selected = -1;
    }

    private void restart() {
        position = ChessEngine.Position.initial();
        history.clear();
        history.add(position);
        selected = -1;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_U) { undo(); return true; }
        if (keyCode == GLFW.GLFW_KEY_R) { restart(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
