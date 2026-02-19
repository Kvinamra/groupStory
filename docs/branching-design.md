# Future Feature: Branching Stories

## Overview
The current implementation supports linear story progression where each round produces one winning continuation. The branching feature will allow multiple continuations to be selected, creating a choose-your-own-adventure style narrative.

## Data Model Design

### Current Structure
```
Story → StoryLine (position: 1) → StoryLine (position: 2) → StoryLine (position: 3)
```

### Branching Structure
```
Story
├─ StoryLine (position: 1, branch: main)
├─ StoryLine (position: 2, branch: main)
    ├─ StoryLine (position: 3, branch: main)
    ├─ StoryLine (position: 3, branch: alt-1, parentLineId: <line2.id>)
    └─ StoryLine (position: 3, branch: alt-2, parentLineId: <line2.id>)
```

### Already Implemented (Future-Proof)
- `StoryLine.parentLineId` (UUID, nullable)
- `StoryLine.branchName` (String, default: "main")
- Repository methods support branch filtering
- API responses return arrays (even with single path)

## Implementation Plan

### Phase 1: Backend Changes

1. **Story Model Enhancement**
   - Add `allowBranching` boolean field (default: false)
   - Add `maxBranchesPerRound` integer field (default: 1)

2. **Service Layer Updates**
   ```java
   // In StoryService.closeRound()
   if (story.getAllowBranching()) {
       List<Comment> winners = getTopNComments(story, story.getMaxBranchesPerRound());
       for (Comment winner : winners) {
           createBranch(story, winner);
       }
   }
   ```

3. **New Service Methods**
   - `getBranches(UUID storyId)` - Returns list of branch names
   - `getStoryLinesByBranch(UUID storyId, String branch)` - Filtered lines
   - `createBranch(Story, Comment)` - Creates new branch with unique name

### Phase 2: Frontend Changes

1. **Story View Template**
   - Add branch selector dropdown
   - Display branch tree visualization
   - Show "You are here" indicator

2. **Create Story Form**
   - Checkbox: "Enable branching"
   - Input: "Max branches per round" (1-5)

3. **Navigation UI**
   ```html
   <div class="branch-selector">
     <select id="branch-select">
       <option value="main">Main Path</option>
       <option value="alt-1">Alternative Path 1</option>
       <option value="alt-2">Alternative Path 2</option>
     </select>
   </div>
   ```

### Phase 3: Database Changes

**Migration**: V2__add_branching_support.sql
```sql
ALTER TABLE stories ADD COLUMN allow_branching BOOLEAN DEFAULT FALSE;
ALTER TABLE stories ADD COLUMN max_branches_per_round INTEGER DEFAULT 1;

CREATE INDEX idx_story_lines_branch ON story_lines(story_id, branch_name);
CREATE INDEX idx_story_lines_parent ON story_lines(parent_line_id);
```

## Branch Naming Convention
- Main branch: `"main"`
- Alternative branches: `"alt-{number}"` or `"choice-{description}"`
- Example: `"choice-left-door"`, `"choice-right-door"`

## UI/UX Considerations

### Branch Visualization
```
Line 1: Once upon a time...
  |
Line 2: A brave knight appeared.
  |
  ├─ [Main] Line 3: He drew his sword.
  ├─ [Alt 1] Line 3: He fled in terror.
  └─ [Alt 2] Line 3: He started singing.
```

### Reader Experience
- Default: Show main branch only
- "Explore paths" button reveals branch tree
- Click branch to switch view
- Breadcrumb navigation

## API Endpoints (Future)

```
GET  /api/stories/{id}/branches
GET  /api/stories/{id}/lines?branch={branchName}
POST /api/stories/{id}/close-round
  Body: { branchesToCreate: 2 }
```

## Challenges & Solutions

### Challenge 1: Complexity
- **Solution**: Hide branching by default, opt-in feature

### Challenge 2: Vote Splitting
- **Solution**: Separate vote pools per branch decision point

### Challenge 3: Abandoned Branches
- **Solution**: Display popularity metrics, allow branch deletion

### Challenge 4: Story Length Explosion
- **Solution**: Limit max branches (e.g., 3 per decision)

## Testing Strategy

1. Create branch-enabled story
2. Submit multiple continuations
3. Close round, select 2 winners
4. Verify both branches created
5. Test navigation between branches
6. Verify vote counts isolated per branch

## Timeline Estimate
- Backend: 2-3 days
- Frontend: 3-4 days
- Testing: 1-2 days
- **Total: 1-2 weeks**

## Backward Compatibility
- All existing stories continue as single-branch (main)
- No breaking changes to API
- UI seamlessly displays both types

---

**Status**: Designed, not yet implemented
**Priority**: P2 (Post-MVP)
**Owner**: TBD
