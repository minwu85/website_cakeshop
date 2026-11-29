-- Sample data v0.1.1. Admin/user accounts are NOT seeded: passwords must be BCrypt
-- hashes, which arrive with the auth module in 0.2.0.
USE cakeshop;

INSERT INTO cake_type (type_name, description) VALUES
  ('Birthday Cake', 'Celebration cakes'),
  ('Chocolate Cake', 'Rich cocoa cakes'),
  ('Fruit Cake', 'Fresh seasonal fruit'),
  ('Cheesecake', 'Creamy baked or chilled cheesecakes');

INSERT INTO cake (cake_code, cake_name, type_id, price, size, ingredients, allergens, description,
                  make_hours, storage_days, storage_tip, stock) VALUES
  ('C001', 'Chocolate Birthday Cake', 1, 45.00, '8 inch', 'Chocolate, cream, eggs, flour, sugar',
   'Milk, eggs, gluten', 'Classic chocolate sponge with cream.', 24, 3, 'Refrigerate at 4C', 10),
  ('C002', 'Strawberry Fresh Cake', 3, 38.00, '6 inch', 'Strawberry, cream, eggs, flour',
   'Milk, eggs, gluten', 'Light sponge with fresh strawberries.', 12, 2, 'Refrigerate at 4C', 10),
  ('C003', 'New York Cheesecake', 4, 42.00, '8 inch', 'Cream cheese, biscuit base, eggs, sugar',
   'Milk, eggs, gluten', 'Dense, creamy baked cheesecake.', 24, 4, 'Refrigerate at 4C', 8);

INSERT INTO team_member (name, role, bio, sort_no) VALUES
  ('Sample Baker', 'Head Baker', 'Placeholder team member.', 1);

INSERT INTO blog (title, content, category, status) VALUES
  ('Why cakes need time', 'A good cake is not rushed. Sponge needs to cool, cream needs to set, and decorations are done by hand. That is why every cake page shows how many hours it takes to make. Please order ahead.', 'KNOWLEDGE', 1),
  ('Storing your cake', 'Cream cakes keep best in the refrigerator at about 4 C. Take a slice out 20 minutes before serving so the flavour opens up. Always check the allergen list on the cake page before you order.', 'KNOWLEDGE', 1),
  ('Hello from our kitchen', 'Meet the team who bake your cakes every morning. More stories coming soon.', 'TEAM', 1);
