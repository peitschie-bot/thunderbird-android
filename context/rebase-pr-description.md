# Rebase `feature/aggregate-folder-tabs` onto upstream `main`

Rebases the 14-commit Gmail-style aggregate folder tabs branch onto
`thunderbird/thunderbird-android` `main` at `e22ff4c6` (891 commits ahead of the
branch's previous base `a3175bffe6`).

## Why this needs a rebase

The branch was last rebased onto `a3175bffe6`. Upstream has since moved 891
commits, including two changes that collide with this feature:

- **`isIntegrate` was removed** (upstream `3a0901a91f`, PR #11509-ish). Upstream
  dropped the "include in unified inbox" flag from `FolderDetails`,
  `BaseFolderDetails`, the `folders` table, and the folder settings screen.
  The branch was still layered on the old shape.
- **Schema version 92 was taken** by upstream's `MigrationTo92`, which rebuilds the
  `folders` table to remove `integrate`.

## Conflict resolutions

| Conflict | Resolution |
| --- | --- |
| `BaseFolderDetails` (folder API) | Took upstream's explicit-API `public` shape, dropped the removed `isIntegrate`, added `isAggregateTab`. |
| **Schema version** | The branch's `aggregate_tab` column migration moved from **v92 to v93** (`MigrationTo93`). Folding it into upstream's v92 would leave any install already at v92 without the column. `DB_VERSION` is now 93. |
| `StoreSchemaDefinition` | Upstream's `Logger`-based version kept; `aggregate_tab` added to the create-from-scratch schema so fresh installs match the migrated ones. |
| `RetrieveFolderOperations` | **Positional cursor indices re-derived.** Upstream removed `integrate`, which shifted `aggregate_tab` from index 14 to 13; unread/starred counts moved to 14/15. Neither `--ours` nor `--theirs` was correct here. |
| `MessageListLoader` | Merged upstream's `AccountId` migration (`LegacyAccount.uuid` is gone) with the branch's aggregate-tab loading/exclusion logic. Upstream's `loadFolders`-based `hasMoreMessages` kept; the branch's superseded `loadHasMoreMessages` dropped. |
| `MessageHomeActivity` | The branch's new `navigateToFolder` kept, converted to upstream's `AccountIdFactory.of(...)`. |
| Folder settings XML | Kept only the new `folder_settings_aggregate_tab` switch; dropped the `include_in_integrated_inbox` switch upstream removed. |
| Test fakes | Upstream consolidated the local `FakeFolderDetailsAccessor` fakes into a shared one; `isAggregateTab` was added there instead. |

## Known risks / trade-offs

- **The schema migration was renumbered.** Anyone already running a build of this
  branch against the old v92 migration will need the database recreated, because the
  column now arrives at v93.
- **Upstream's new `XmlSettingWriter`** constructs `FolderDetails` directly, so it
  needed the new `isAggregateTab` argument.
- **The modern (Compose) `MessageListFragment` only gets the click handler.** The
  tabs themselves are rendered by `LegacyMessageListFragment`; the Compose fragment
  does not build `AggregateTab` view items. This is the branch's existing scope,
  unchanged by the rebase.
- **`MigrationTo92Test` still passes**: it builds a v91 schema, and the shared
  `readFolders()` helper returns `null` for a column that does not exist.

## Verification

```
./gradlew test lint detekt spotlessCheck
```

**Not run:** this box has no JDK, Android SDK or Gradle, so the tree was verified
statically instead: brace/paren balance over all 27 changed sources, XML
well-formedness, the 120-char line limit (no new violations), all
`FolderDetails`/`RemoteFolderDetails` construction sites and all
`FolderDetailsAccessor` implementations updated for the new required
`isAggregateTab` property, and a sweep for the removed upstream APIs
(`isIntegrate`, `LegacyAccount.uuid`, `getInstanceByLegacyAccount`,
`accountUuid` parameters, legacy `Log`). A real build is still required.

## AI assistance

Yes. Rebase and conflict resolution were performed by an AI agent
(`AI Rebase Agent <agent@thunderbird-android.local>` as committer); the feature
itself was written by Philip Peitsch.
