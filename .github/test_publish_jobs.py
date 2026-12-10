import json, unittest

from publish_jobs import missing, outputs


class MissingTest(unittest.TestCase):
    def test_skips_what_curseforge_has(self):
        pairs = missing(["26.3-fabric", "26.4-fabric"], "1.1", {"NetherPortalAccessibility-1.1-26.3-fabric.jar"})
        self.assertEqual(pairs, [("26.4-fabric", "Curseforge")])

    def test_other_versions_do_not_count(self):
        pairs = missing(["26.3-fabric"], "1.2", {"NetherPortalAccessibility-1.1-26.3-fabric.jar"})
        self.assertEqual(pairs, [("26.3-fabric", "Curseforge")])

    def test_nothing_missing(self):
        self.assertEqual(missing(["1.21.1-forge"], "1.1", {"NetherPortalAccessibility-1.1-1.21.1-forge.jar"}), [])

    def test_outputs_build_each_node_once(self):
        nodes, jobs = outputs([("26.4-fabric", "Curseforge")])
        self.assertEqual(json.loads(nodes.removeprefix("nodes=")), ["26.4-fabric"])
        self.assertEqual(len(json.loads(jobs.removeprefix("jobs="))), 1)


if __name__ == "__main__":
    unittest.main()
