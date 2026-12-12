package com.mensstore.config;

import com.mensstore.model.Product;
import com.mensstore.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;

    public DataSeeder(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }

        List<Product> products = List.of(
            new Product(
                "Classic Oxford Button-Down Shirt",
                "classic-oxford-button-down",
                "Shirts",
                new BigDecimal("68.00"),
                "Tailored from mid-weight 100% cotton Oxford cloth with a structured button-down collar and chest pocket. Built for workdays and relaxed weekends.",
                "White",
                "S,M,L,XL",
                "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=800&q=80",
                35
            ),
            new Product(
                "Relaxed Linen Resort Shirt",
                "relaxed-linen-resort-shirt",
                "Shirts",
                new BigDecimal("74.00"),
                "Breathable European flax linen cut in a relaxed silhouette with a camp collar and mother-of-pearl buttons.",
                "Olive",
                "S,M,L,XL",
                "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?auto=format&fit=crop&w=800&q=80",
                24
            ),
            new Product(
                "Heavyweight Cotton Crew Tee",
                "heavyweight-cotton-crew-tee",
                "T-Shirts",
                new BigDecimal("34.00"),
                "240gsm combed organic cotton jersey with a dense ribbed neckline that holds its shape wash after wash.",
                "Charcoal",
                "S,M,L,XL",
                "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=800&q=80",
                60
            ),
            new Product(
                "Supima Pocket T-Shirt",
                "supima-pocket-tshirt",
                "T-Shirts",
                new BigDecimal("38.00"),
                "Ultra-soft long-staple Supima cotton tee finished with a clean chest pocket and tailored shoulder seams.",
                "Navy",
                "S,M,L,XL",
                "https://images.unsplash.com/photo-1583743814966-8936f5b7be1a?auto=format&fit=crop&w=800&q=80",
                50
            ),
            new Product(
                "Slim Tapered Stretch Chinos",
                "slim-tapered-stretch-chinos",
                "Trousers",
                new BigDecimal("82.00"),
                "Peached cotton twill with 2% elastane for all-day movement. Clean front, tapered leg, and reinforced pocket bags.",
                "Khaki",
                "30,32,34,36",
                "https://images.unsplash.com/photo-1473966968600-fa801b869a1a?auto=format&fit=crop&w=800&q=80",
                40
            ),
            new Product(
                "Selvedge Raw Denim Jeans",
                "selvedge-raw-denim-jeans",
                "Trousers",
                new BigDecimal("118.00"),
                "13.5oz Japanese selvedge denim in a modern straight fit. Designed to break in and develop character over years of wear.",
                "Indigo",
                "30,32,34,36",
                "https://images.unsplash.com/photo-1542272604-787c3835535d?auto=format&fit=crop&w=800&q=80",
                28
            ),
            new Product(
                "Pleated Wool-Blend Trousers",
                "pleated-wool-blend-trousers",
                "Trousers",
                new BigDecimal("110.00"),
                "Sharp single-pleat dress trousers woven from a crease-resistant wool blend for effortless drape.",
                "Slate Grey",
                "30,32,34,36",
                "https://images.unsplash.com/photo-1594938298603-c8148c4dae35?auto=format&fit=crop&w=800&q=80",
                20
            ),
            new Product(
                "Canvas Chore Work Jacket",
                "canvas-chore-work-jacket",
                "Jackets",
                new BigDecimal("135.00"),
                "Unlined 12oz washed duck canvas jacket with three utility patch pockets and durable matte metal buttons.",
                "Espresso",
                "S,M,L,XL",
                "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=800&q=80",
                18
            ),
            new Product(
                "Water-Resistant Bomber Jacket",
                "water-resistant-bomber-jacket",
                "Jackets",
                new BigDecimal("148.00"),
                "Minimalist matte nylon bomber with lightweight recycled insulation, two-way zipper, and rib-knit trim.",
                "Black",
                "S,M,L,XL",
                "https://images.unsplash.com/photo-1551028719-00167b16eac5?auto=format&fit=crop&w=800&q=80",
                22
            ),
            new Product(
                "Tailored Wool Overcoat",
                "tailored-wool-overcoat",
                "Jackets",
                new BigDecimal("225.00"),
                "Mid-thigh structured overcoat in brushed Italian wool blend with notch lapels and satin-lined sleeves.",
                "Camel",
                "S,M,L,XL",
                "https://images.unsplash.com/photo-1539533018447-632fcce6687f?auto=format&fit=crop&w=800&q=80",
                12
            ),
            new Product(
                "Merino Wool Crewneck Sweater",
                "merino-wool-crewneck-sweater",
                "Knitwear",
                new BigDecimal("95.00"),
                "Fine-gauge extra-fine Australian merino wool sweater that layers smoothly over shirts or tees without bulk.",
                "Forest Green",
                "S,M,L,XL",
                "https://images.unsplash.com/photo-1614975059251-992f11792b9f?auto=format&fit=crop&w=800&q=80",
                30
            ),
            new Product(
                "Waffle-Knit Half-Zip Pullover",
                "waffle-knit-half-zip",
                "Knitwear",
                new BigDecimal("88.00"),
                "Textured cotton-wool waffle knit with a brushed silver zip collar for crisp autumn and winter days.",
                "Oatmeal",
                "S,M,L,XL",
                "https://images.unsplash.com/photo-1576566588028-4147f3842f27?auto=format&fit=crop&w=800&q=80",
                26
            )
        );

        productRepository.saveAll(products);
    }
}
