package dev.hodos.core.port;

import dev.hodos.core.finding.Finding;
import java.util.List;

/**
 * The gates' verdict on a capability's draft page: given the page's text, it returns the findings
 * the real gates report over the tree with that page in place, each naming its gate and a line of
 * the page. None means the draft passes.
 */
@FunctionalInterface
public interface DraftJudge {

  List<Finding> judge(String page);
}
