package com.example.productstore.service;



import java.io.IOException;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.productstore.entity.Product;
import com.example.productstore.repository.ProductRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ProductService 
{
	//instead of url we can /must use secure_url
	private ProductRepository productrepo;
	private Cloudinary cloudinary;
	
	public  Product addProduct(Product product,MultipartFile file)
	{
		Map<?,?> uploadResult = null;
		try
		{
			uploadResult = cloudinary.uploader().upload(file.getBytes(),ObjectUtils.asMap("resource_type","auto"));     //"folder", "ecommerce_products"
		}catch(IOException e)
		{
			e.printStackTrace();
		}
		
		String url = uploadResult.get("url").toString();
		String publicId = uploadResult.get("public_id").toString();
		
		
		Product pr = new Product();
		pr.setTitle(product.getTitle());
		pr.setPrice(product.getPrice());
		pr.setStock(product.getStock());
		pr.setCategory(product.getCategory());
		pr.setImageurl(url);
		pr.setPublicid(publicId);
		return productrepo.save(pr);
	}

    public Product findProductById(Long id)
    {
    	return productrepo.findById(id).orElseThrow(()->new RuntimeException("Product not found with id: "+ id));
    }
    
    
    public Page<Product> getAllProducts(int page, int size,String sortBy,String direction)
    {
    	
    	Sort sort = direction.equalsIgnoreCase(Sort.Direction.ASC.name())?Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
    	Pageable pageable = PageRequest.of(page, size,sort);
    	return productrepo.findAll(pageable);
    }
    
    
    // We use ObjectUtils.asMap("invalidate", true) instead of ObjectUtils.emptyMap().
    // ObjectUtils.emptyMap() passes zero runtime arguments, leaving cloud settings at default (invalidate=false).
    // "invalidate" -> true forces Cloudinary to instantly purge this file from its global Content Delivery Network (CDN) edge caches.
    // This ensures the image URL breaks immediately across the entire internet, preventing "ghost" images.
    
    
    //the product record only gets deleted from the database ,and not from the cloud.it should also get deleted from cloud , for that we need public_id of the product image.
    public boolean deleteProductById(Long id) {
        return productrepo.findById(id).map(product->{
        	if(product.getPublicid() != null)
        	{
        		try {
        			cloudinary.uploader().destroy(product.getPublicid(),ObjectUtils.asMap("invalidate",true));
        		}catch(IOException e)
        		{
        			e.printStackTrace();
        		}
        	}
        	productrepo.deleteById(id);
        	return true;
        }).orElse(false);
    }
    
    public Product updateProduct(Long id,Product product,MultipartFile file)
    {
    	 if (product == null) {
    	        throw new IllegalArgumentException("Request payload product data cannot be null");
    	    }
    	
    	Product pr = productrepo.findById(id).orElseThrow(()-> new RuntimeException("Product not found with id: "+ id));
    	
    	pr.setTitle(product.getTitle());
    	pr.setPrice(product.getPrice());
    	pr.setStock(product.getStock());
    	pr.setCategory(product.getCategory());
    	
    	if(file != null)
    	{
    		try
    		{
    			if(pr.getPublicid() != null)
    			{
    				cloudinary.uploader().destroy(pr.getPublicid(),ObjectUtils.asMap("invalidate",true));
    			}
    			Map<?,?> uploadResult = cloudinary.uploader().upload(file.getBytes(),ObjectUtils.asMap("resource_type","auto"));
    			String url = uploadResult.get("url").toString();
    			String publicId = uploadResult.get("public_id").toString();
    			pr.setImageurl(url);
    			pr.setPublicid(publicId);
    			
    		}catch(IOException e)
    		{
    			e.printStackTrace();
    		}
    		
    	}
    	return productrepo.save(pr);
    }
    
}
















// another way of implementing update
/*
 * // If you pass the existing public_id, Cloudinary overwrites the file in place 
// without you needing to call destroy() first!
Map<?, ?> uploadResult = cloudinary.uploader().upload(
        file.getBytes(), 
        ObjectUtils.asMap(
            "resource_type", "auto",
            "public_id", pr.getPublicid(), // Forces the cloud to reuse the old ID
            "invalidate", true             // Refreshes the global CDN cache immediately
        )
);

*
*Using this approach, Cloudinary skips creating a new ID, matches your database style perfectly, and cleans up your code by removing the destroy() block entirely.
*/
 