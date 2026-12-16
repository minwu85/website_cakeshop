-- Sample data (types and cakes are added by sql/demo-cakes.sql). Admin/user accounts are NOT seeded: passwords must be BCrypt
-- hashes, which arrive with the auth module in 0.2.0.
USE cakeshop;


-- The cakes themselves are in sql/demo-cakes.sql (8 types, 18 cakes with pictures).

INSERT INTO team_member (name, role, bio, sort_no) VALUES
  ('Sample Baker', 'Head Baker', 'Placeholder team member.', 1);

INSERT INTO blog (title, content, category, status) VALUES
  ('Why cakes need time', 'A good cake is not rushed. Sponge needs to cool, cream needs to set, and decorations are done by hand. That is why every cake page shows how many hours it takes to make. Please order ahead.', 'KNOWLEDGE', 1),
  ('Storing your cake', 'Cream cakes keep best in the refrigerator at about 4 C. Take a slice out 20 minutes before serving so the flavour opens up. Always check the allergen list on the cake page before you order.', 'KNOWLEDGE', 1),
  ('Hello from our kitchen', 'Meet the team who bake your cakes every morning. More stories coming soon.', 'TEAM', 1);
