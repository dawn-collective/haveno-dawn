# Maintaining Dawn

This integration candidate uses Haveno v1.14.0 (2312d05b48c92478c7f7a60816e9e9420c307a86) and the Dawn v1.6.0 network settings. The local build number is 1.14.1. No release or network availability is implied.

## Build and review

Use a full JDK 21, the upstream Gradle wrapper, Make and Python 3. From a clean checkout run

```bash
python3 scripts/check_dawn.py
make
```

The packaged desktop defaults to XMR_MAINNET and the existing Haveno-dawn directory. Keep it closed during testing. Use only disposable profiles and upstream local regtest facilities for integration tests. Never copy a live wallet into CI. Do not rely on the upstream public stagenet, Tails or Whonix instructions for Dawn.

## Next release

Run `bash scripts/dawn-sync.sh vX.Y.0` with the exact next stable tag on a committed Dawn branch. The helper fetches into a private tag namespace and creates a sibling worktree. It stops before the merge commit. Confirm the upstream commit independently. Resolve any conflicts in the new worktree and keep the latest upstream build and lifecycle code. Use `git merge --abort` there to cancel an in-progress merge.

Choose the network build number. Update Version.java, SeedNodeMain.java, gradle/libs.versions.toml, macOS Info.plist and Linux metainfo. Keep the upstream protocol and storage revisions unless a network migration requires changes. Review DawnConfig, the mainnet seed file and the four authority bindings. Digests in check_dawn.py record the supplied v1.6.0 baseline. Update them only for a verified rotation. Keep the upstream local and stagenet authorities for development. Keep the standard 200 KiB ordinary message limit. Do not combine fee changes with a version bump.

Review the staged diff and any new files. Run the checks above, including the upstream build on all CI platforms. Verify local maker, taker and dispute flows, restart, test profile migration, existing offers, pending trades, and mixed-version operation with network operators. Validate packaging and update consent. The client checks the original Dawn GitHub repository only after opt-in. No installer is downloaded. The check requires SOCKS with remote DNS.

Commit the merge after testing. In the original worktree use `git merge --ff-only integration/dawn-vX.Y.0` if it is still appropriate. No automatic push is performed. Coordinate the deployment with seed operators and arbitrators before publishing clients. Tag pushes matching the built version can trigger the upstream release job.
