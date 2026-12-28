#!/bin/sh
# Counts the split-subjects advices over two public trees and draws the labelled sample. The advice was deleted from
# release; it is rebuilt from the commit before its deletion with one line added to Recommenders.all.
# Usage: OLD=<worktree of 6a00205e, `new SplitSubjectsRecommender()` appended to Recommenders.all, :cli:installDist built>
#        TREE=<git archive of the hodos commit under test> JAGT=<copy of jagt's openspec folder, in a folder of its own> sh run.sh
set -eu
OLD=${OLD:?}; TREE=${TREE:?}; JAGT=${JAGT:?}
H=$OLD/cli/build/install/hodos/bin/hodos
(cd "$TREE" && "$H" advise --no-cache --format json .) | grep -c '"kind" : "split-subjects"'
(cd "$JAGT" && "$H" advise --no-cache --format json .) | grep -c '"kind" : "split-subjects"'
# The sample: random.seed(28), then random.sample of 30 over the hodos advices sorted by requirement id (Python 3).
