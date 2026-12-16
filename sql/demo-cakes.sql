-- Demo range v1.1.0: 8 occasions/types and 18 cakes with pictures (src/main/webapp/images/cakes/*.svg).
-- Safe to run again: types are added only if missing, cakes are updated by their unique cake_code.
USE cakeshop;

INSERT INTO cake_type (type_name, description)
SELECT t.n, t.d FROM (
  SELECT 'Birthday' n, 'Candles, sprinkles and big smiles' d UNION ALL
  SELECT 'Chocolate', 'Rich cocoa for chocolate lovers' UNION ALL
  SELECT 'Fruit', 'Fresh seasonal fruit and light cream' UNION ALL
  SELECT 'Cheesecake', 'Creamy baked and chilled cheesecakes' UNION ALL
  SELECT 'Wedding', 'Elegant tiers and naked cakes' UNION ALL
  SELECT 'Celebration', 'For anniversaries, graduations and parties' UNION ALL
  SELECT 'Seasonal', 'Limited flavours that follow the seasons' UNION ALL
  SELECT 'Cupcakes', 'Single-serve treats, sold in boxes'
) t WHERE NOT EXISTS (SELECT 1 FROM cake_type x WHERE x.type_name = t.n);

INSERT INTO cake (cake_code, cake_name, type_id, price, size, ingredients, allergens, description,
                  make_hours, storage_days, storage_tip, image, stock, status, tag)
VALUES
('C001','Chocolate Birthday Cake',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Birthday'),45.00,'8 inch','Dark chocolate, butter, eggs, flour, sugar, cream','Milk, eggs, gluten','Three soft chocolate sponges, cocoa buttercream and a glossy chocolate drip. Comes with candles and sprinkles.',24,3,'Refrigerate at 4C, serve at room temperature','c001.svg',12,1,'BESTSELLER'),
('C002','Strawberry Fresh Cake',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Fruit'),38.00,'6 inch','Strawberries, vanilla sponge, whipped cream, eggs, flour','Milk, eggs, gluten','Light vanilla sponge, whipped cream and a crown of fresh strawberries.',12,2,'Refrigerate at 4C and eat within 2 days','c002.svg',10,1,'BESTSELLER'),
('C003','New York Cheesecake',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Cheesecake'),42.00,'8 inch','Cream cheese, biscuit base, eggs, sugar, berries','Milk, eggs, gluten','Dense, creamy baked cheesecake on a buttery biscuit base with a berry sauce.',24,4,'Refrigerate at 4C','c003.svg',8,1,'BESTSELLER'),
('C004','Red Velvet Dream',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Celebration'),48.00,'8 inch','Buttermilk, cocoa, cream cheese, butter, flour, eggs','Milk, eggs, gluten','Velvety red sponge with tangy cream cheese frosting and cake crumbs.',24,3,'Refrigerate at 4C','c004.svg',9,1,'NEW'),
('C005','Rainbow Celebration Cake',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Birthday'),52.00,'8 inch','Vanilla sponge, food colouring, buttercream, sprinkles','Milk, eggs, gluten','Five bright layers hidden under soft vanilla frosting - the slice makes everyone smile.',36,3,'Refrigerate at 4C','c005.svg',7,1,'NEW'),
('C006','Classic Wedding Tiers',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Wedding'),138.00,'3 tiers (serves 40)','Vanilla sponge, white chocolate buttercream, sugar pearls, fresh flowers','Milk, eggs, gluten','Three elegant white tiers decorated with sugar pearls and fresh blossoms. Please order at least 3 days ahead.',72,3,'Refrigerate, bring to room temperature 1 hour before serving','c006.svg',3,1,NULL),
('C007','Blueberry Cloud Cake',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Fruit'),40.00,'7 inch','Blueberries, lilac cream, vanilla sponge, eggs, flour','Milk, eggs, gluten','Cloud-soft cream, a blueberry compote filling and a heap of fresh blueberries.',18,2,'Refrigerate at 4C','c007.svg',8,1,NULL),
('C008','Matcha Green Tea Cake',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Celebration'),46.00,'7 inch','Matcha, cream, eggs, flour, sugar, gold leaf','Milk, eggs, gluten','Earthy matcha sponge with light cream, a touch of gold leaf and two ripe berries.',24,3,'Refrigerate at 4C','c008.svg',6,1,'NEW'),
('C009','Lemon Sunshine Cake',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Fruit'),36.00,'7 inch','Lemon, butter, eggs, flour, sugar, lemon curd','Milk, eggs, gluten','Zesty lemon sponge filled with lemon curd and finished with fresh lemon slices.',18,3,'Refrigerate at 4C','c009.svg',10,1,NULL),
('C010','Salted Caramel Drip',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Celebration'),50.00,'8 inch','Caramel, butter, sea salt, eggs, flour, chocolate curls','Milk, eggs, gluten','Golden caramel sponge, silky salted caramel drip, gold flakes and chocolate curls.',24,4,'Refrigerate at 4C','c010.svg',8,1,'BESTSELLER'),
('C011','Triple Chocolate Fudge',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Chocolate'),54.00,'8 inch','Dark, milk and white chocolate, butter, eggs, flour, cherries','Milk, eggs, gluten, may contain nuts','Three kinds of chocolate in one fudgy cake, with a dark ganache drip and a cherry on top.',24,4,'Refrigerate at 4C','c011.svg',9,1,'BESTSELLER'),
('C012','Mango Passion Mousse',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Fruit'),44.00,'7 inch','Mango, passion fruit, cream, gelatine, sponge','Milk, eggs, gluten','Tropical mousse layers with fresh mango cubes - bright, sweet and a little tangy.',24,2,'Keep chilled, eat within 2 days','c012.svg',6,1,'NEW'),
('C013','Coffee Tiramisu Cake',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Celebration'),47.00,'8 inch','Espresso, mascarpone, cocoa, sponge fingers, eggs','Milk, eggs, gluten, caffeine','Espresso-soaked layers, mascarpone cream and a dusting of cocoa.',24,3,'Refrigerate at 4C','c013.svg',7,1,NULL),
('C014','Pumpkin Spice Autumn Cake',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Seasonal'),43.00,'8 inch','Pumpkin, cinnamon, nutmeg, cream cheese, walnuts, flour','Milk, eggs, gluten, tree nuts','Moist spiced pumpkin sponge with cream cheese icing. Autumn only.',24,3,'Refrigerate at 4C','c014.svg',5,1,'SEASONAL'),
('C015','Winter Berry Wreath Cake',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Seasonal'),49.00,'8 inch','Vanilla sponge, white chocolate cream, cranberries, sugar pearls','Milk, eggs, gluten','A snowy white cake with holly leaves, red berries and pearls for the winter table.',24,3,'Refrigerate at 4C','c015.svg',5,1,'SEASONAL'),
('C016','Cupcake Party Box (12)',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Cupcakes'),32.00,'Box of 12','Vanilla and chocolate sponge, buttercream, sprinkles, cherries','Milk, eggs, gluten','Twelve mixed cupcakes with pink, cream and blue frosting - ready for any party.',12,2,'Keep in a cool place, eat within 2 days','c016.svg',14,1,NULL),
('C017','Rose Garden Naked Cake',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Wedding'),95.00,'3 layers (serves 20)','Vanilla sponge, cream, sugared roses, flour, eggs','Milk, eggs, gluten','A rustic naked cake with soft cream and a garland of sugar roses.',48,3,'Refrigerate at 4C','c017.svg',4,1,NULL),
('C018','Vanilla Bean Cupcakes (6)',(SELECT MIN(type_id) FROM cake_type WHERE type_name='Cupcakes'),19.00,'Box of 6','Vanilla beans, butter, eggs, flour, buttercream','Milk, eggs, gluten','Six classic vanilla bean cupcakes with a swirl of buttercream.',12,2,'Keep in a cool place, eat within 2 days','c018.svg',20,1,NULL)
ON DUPLICATE KEY UPDATE cake_name=VALUES(cake_name), type_id=VALUES(type_id), price=VALUES(price), size=VALUES(size),
  ingredients=VALUES(ingredients), allergens=VALUES(allergens), description=VALUES(description), make_hours=VALUES(make_hours),
  storage_days=VALUES(storage_days), storage_tip=VALUES(storage_tip), image=VALUES(image), tag=VALUES(tag);
