package dev.hodos.check;

import dev.hodos.core.graph.Node;
import java.util.List;

final class IndexOwners {

  private IndexOwners() {}

  static boolean covers(List<String> pages, String page, Node capability) {
    List<String> owners =
        pages.stream().filter(each -> folderOf(each).isEmpty() || under(each, capability)).toList();
    return pages.size() == 1 || owners.isEmpty() || owners.contains(page);
  }

  private static boolean under(String page, Node capability) {
    return capability.span().file().startsWith(folderOf(page));
  }

  private static String folderOf(String page) {
    int slash = page.lastIndexOf('/');
    return slash < 0 ? "" : page.substring(0, slash + 1);
  }
}
