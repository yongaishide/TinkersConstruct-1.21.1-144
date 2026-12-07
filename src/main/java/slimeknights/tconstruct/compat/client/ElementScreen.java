package slimeknights.tconstruct.compat.client;

import net.minecraft.client.gui.GuiGraphics;
import slimeknights.mantle.client.screen.element.ScreenElement;
import net.minecraft.resources.ResourceLocation;

/**
 * Represents a GUI element INSIDE the graphics file.
 * The coordinates all refer to the coordinates inside the graphics.
 *
 * <p>Compatibility copy of Mantle's 1.20-era element, which was replaced by
 * {@code slimeknights.mantle.client.screen.element.ScreenElement}.
 */
public class ElementScreen implements ScreenElement {
  public ResourceLocation texture;
  public final int x;
  public final int y;
  public final int w;
  public final int h;

  public final int texW;
  public final int texH;

  public ElementScreen(ResourceLocation texture, int x, int y, int w, int h, int texW, int texH) {
    this.texture = texture;
    this.x = x;
    this.y = y;
    this.w = w;
    this.h = h;
    this.texW = texW;
    this.texH = texH;
  }

  /** Creates a new element from this texture with the X, Y, width, and height. */
  public ElementScreen move(int x, int y, int width, int height) {
    return new ElementScreen(this.texture, x, y, width, height, this.texW, this.texH);
  }

  /** Creates a new element by offsetting this element by the given amount. */
  public ElementScreen shift(int xd, int yd) {
    return move(x + xd, y + yd, this.w, this.h);
  }

  /**
   * Draws the element at the given x/y coordinates
   *
   * @param xPos X-Coordinate on the screen
   * @param yPos Y-Coordinate on the screen
   */
  public void draw(GuiGraphics graphics, int xPos, int yPos, int blitOffset) {
    graphics.blit(this.texture, xPos, yPos, blitOffset, this.x, this.y, this.w, this.h, this.texW, this.texH);
  }

  /**
   * Draws the element at the given x/y coordinates
   *
   * @param xPos X-Coordinate on the screen
   * @param yPos Y-Coordinate on the screen
   */
  public void draw(GuiGraphics graphics, int xPos, int yPos) {
    this.draw(graphics, xPos, yPos, 0);
  }

  @Override
  public int width() {
    return this.w;
  }

  @Override
  public int height() {
    return this.h;
  }

  @Override
  public void drawInternal(GuiGraphics graphics, int xPos, int yPos, int blitOffset, int uOffset, int vOffset, int width, int height) {
    graphics.blit(this.texture, xPos, yPos, blitOffset, uOffset, vOffset, width, height, this.texW, this.texH);
  }
}
