package slimeknights.tconstruct.compat.client.book;

import java.lang.reflect.Field;
import slimeknights.mantle.client.screen.book.BookScreen;
import slimeknights.mantle.client.screen.book.element.BookElement;

/** Access bridge for Mantle's protected {@code BookElement.parent} field. */
public final class BookElementHelper {
  private static final Field PARENT;

  static {
    try {
      PARENT = BookElement.class.getDeclaredField("parent");
      PARENT.setAccessible(true);
    } catch (ReflectiveOperationException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private BookElementHelper() {}

  public static void setParent(BookElement element, BookScreen screen) {
    try {
      PARENT.set(element, screen);
    } catch (IllegalAccessException e) {
      throw new IllegalStateException(e);
    }
  }

  public static BookScreen getParent(BookElement element) {
    try {
      return (BookScreen) PARENT.get(element);
    } catch (IllegalAccessException e) {
      throw new IllegalStateException(e);
    }
  }
}