#!/bin/bash
echo "🧹 Cleaning database..."

docker exec remakeit_db psql -U postgres -d remakeit << SQL
DELETE FROM videos;
DELETE FROM users;
ALTER SEQUENCE users_id_seq RESTART WITH 1;
ALTER SEQUENCE videos_id_seq RESTART WITH 1;
SQL

echo "✅ Database cleaned!"
echo ""
echo "Current state:"
docker exec remakeit_db psql -U postgres -d remakeit -c "SELECT COUNT(*) as users FROM users;"
docker exec remakeit_db psql -U postgres -d remakeit -c "SELECT COUNT(*) as videos FROM videos;"
