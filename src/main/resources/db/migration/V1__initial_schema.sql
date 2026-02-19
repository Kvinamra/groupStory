-- Database migration V1: Initial schema
-- Create users table
CREATE TABLE users (
    id UUID PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE,
    password VARCHAR(255),
    is_anonymous BOOLEAN NOT NULL DEFAULT FALSE,
    anonymous_comment_count INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL
);

-- Create user roles table
CREATE TABLE user_roles (
    user_id UUID NOT NULL,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create stories table
CREATE TABLE stories (
    id UUID PRIMARY KEY,
    author_id UUID NOT NULL,
    title VARCHAR(100) NOT NULL,
    opening_line VARCHAR(280) NOT NULL,
    status VARCHAR(20) NOT NULL,
    next_round_closes_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    closed_at TIMESTAMP,
    view_count BIGINT NOT NULL DEFAULT 0,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create story_lines table
CREATE TABLE story_lines (
    id UUID PRIMARY KEY,
    story_id UUID NOT NULL,
    content VARCHAR(280) NOT NULL,
    author_id UUID NOT NULL,
    position INTEGER NOT NULL,
    parent_line_id UUID,
    branch_name VARCHAR(50) NOT NULL DEFAULT 'main',
    added_at TIMESTAMP NOT NULL,
    FOREIGN KEY (story_id) REFERENCES stories(id) ON DELETE CASCADE,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create comments table
CREATE TABLE comments (
    id UUID PRIMARY KEY,
    story_id UUID NOT NULL,
    content VARCHAR(280) NOT NULL,
    author_id UUID NOT NULL,
    vote_count BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL,
    is_winner BOOLEAN NOT NULL DEFAULT FALSE,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (story_id) REFERENCES stories(id) ON DELETE CASCADE,
    FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create votes table
CREATE TABLE votes (
    id UUID PRIMARY KEY,
    comment_id UUID NOT NULL,
    user_id UUID NOT NULL,
    story_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL,
    FOREIGN KEY (comment_id) REFERENCES comments(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (story_id) REFERENCES stories(id) ON DELETE CASCADE,
    UNIQUE (comment_id, user_id)
);

-- Create reports table
CREATE TABLE reports (
    id UUID PRIMARY KEY,
    content_type VARCHAR(20) NOT NULL,
    content_id UUID NOT NULL,
    reporter_id UUID NOT NULL,
    reason VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    reviewed_at TIMESTAMP,
    FOREIGN KEY (reporter_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create indexes for performance
CREATE INDEX idx_stories_status ON stories(status);
CREATE INDEX idx_stories_created_at ON stories(created_at DESC);
CREATE INDEX idx_stories_view_count ON stories(view_count DESC);
CREATE INDEX idx_stories_next_round_closes_at ON stories(next_round_closes_at);
CREATE INDEX idx_stories_author ON stories(author_id);

CREATE INDEX idx_story_lines_story ON story_lines(story_id);
CREATE INDEX idx_story_lines_position ON story_lines(story_id, position);

CREATE INDEX idx_comments_story ON comments(story_id);
CREATE INDEX idx_comments_vote_count ON comments(story_id, vote_count DESC);
CREATE INDEX idx_comments_author ON comments(author_id);

CREATE INDEX idx_votes_comment ON votes(comment_id);
CREATE INDEX idx_votes_user ON votes(user_id);
CREATE INDEX idx_votes_story_user ON votes(story_id, user_id);

CREATE INDEX idx_reports_status ON reports(status);
CREATE INDEX idx_reports_content ON reports(content_type, content_id);
