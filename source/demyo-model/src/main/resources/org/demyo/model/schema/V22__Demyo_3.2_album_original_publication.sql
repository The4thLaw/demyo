-- Issue #331: Add the original publication date of Albums
ALTER TABLE albums
	ADD COLUMN original_publication DATE NULL;
