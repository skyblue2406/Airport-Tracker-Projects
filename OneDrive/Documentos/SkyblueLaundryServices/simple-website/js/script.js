document.addEventListener('DOMContentLoaded', function() {
    // Smooth scrolling for navigation links
    const navLinks = document.querySelectorAll('nav a, .hero-buttons a, .service-link, .pricing-card-footer a');
    
    navLinks.forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            
            const targetId = this.getAttribute('href');
            const targetSection = document.querySelector(targetId);
            
            if (targetSection) {
                window.scrollTo({
                    top: targetSection.offsetTop - 70, // Offset for header height
                    behavior: 'smooth'
                });
            }
        });
    });
    
    // Mobile menu toggle
    const mobileMenuBtn = document.querySelector('.mobile-menu-btn');
    const navMenu = document.querySelector('nav ul');
    
    if (mobileMenuBtn && navMenu) {
        mobileMenuBtn.addEventListener('click', function() {
            navMenu.classList.toggle('active');
            this.classList.toggle('active');
        });
    }
    
    // Hero slider functionality
    const heroSlides = document.querySelectorAll('.hero-slide');
    const heroIndicators = document.querySelectorAll('.hero-indicator');
    const prevHeroBtn = document.querySelector('.prev-slide');
    const nextHeroBtn = document.querySelector('.next-slide');
    let currentHeroSlide = 0;
    
    function showHeroSlide(index) {
        // Hide all slides
        heroSlides.forEach(slide => slide.classList.remove('active'));
        
        // Update indicators
        if (heroIndicators.length) {
            heroIndicators.forEach(indicator => indicator.classList.remove('active'));
            if (heroIndicators[index]) heroIndicators[index].classList.add('active');
        }
        
        // Show the current slide
        if (heroSlides[index]) heroSlides[index].classList.add('active');
        currentHeroSlide = index;
    }
    
    // Set up hero slider controls if they exist
    if (heroSlides.length > 1) {
        // Auto slide change
        let heroSlideInterval = setInterval(() => {
            let nextSlide = (currentHeroSlide + 1) % heroSlides.length;
            showHeroSlide(nextSlide);
        }, 5000);
        
        // Previous slide button
        if (prevHeroBtn) {
            prevHeroBtn.addEventListener('click', function() {
                clearInterval(heroSlideInterval);
                let prevSlide = (currentHeroSlide - 1 + heroSlides.length) % heroSlides.length;
                showHeroSlide(prevSlide);
                
                // Restart auto slide
                heroSlideInterval = setInterval(() => {
                    let nextSlide = (currentHeroSlide + 1) % heroSlides.length;
                    showHeroSlide(nextSlide);
                }, 5000);
            });
        }
        
        // Next slide button
        if (nextHeroBtn) {
            nextHeroBtn.addEventListener('click', function() {
                clearInterval(heroSlideInterval);
                let nextSlide = (currentHeroSlide + 1) % heroSlides.length;
                showHeroSlide(nextSlide);
                
                // Restart auto slide
                heroSlideInterval = setInterval(() => {
                    let nextSlide = (currentHeroSlide + 1) % heroSlides.length;
                    showHeroSlide(nextSlide);
                }, 5000);
            });
        }
        
        // Indicator buttons
        if (heroIndicators.length) {
            heroIndicators.forEach((indicator, index) => {
                indicator.addEventListener('click', function() {
                    clearInterval(heroSlideInterval);
                    showHeroSlide(index);
                    
                    // Restart auto slide
                    heroSlideInterval = setInterval(() => {
                        let nextSlide = (currentHeroSlide + 1) % heroSlides.length;
                        showHeroSlide(nextSlide);
                    }, 5000);
                });
            });
        }
    }
    
    // Service tabs functionality
    const serviceTabs = document.querySelectorAll('.service-tab');
    const serviceContents = document.querySelectorAll('.service-content');
    
    if (serviceTabs.length && serviceContents.length) {
        serviceTabs.forEach(tab => {
            tab.addEventListener('click', function() {
                // Remove active class from all tabs
                serviceTabs.forEach(t => t.classList.remove('active'));
                
                // Add active class to clicked tab
                this.classList.add('active');
                
                // Show corresponding content
                const tabType = this.getAttribute('data-service');
                serviceContents.forEach(content => {
                    content.classList.remove('active');
                    if (content.id === tabType + '-services') {
                        content.classList.add('active');
                    }
                });
            });
        });
    }
    
    // Pricing tabs functionality
    const pricingTabs = document.querySelectorAll('.pricing-tab');
    const pricingContents = document.querySelectorAll('.pricing-content');
    
    if (pricingTabs.length && pricingContents.length) {
        pricingTabs.forEach(tab => {
            tab.addEventListener('click', function() {
                // Remove active class from all tabs
                pricingTabs.forEach(t => t.classList.remove('active'));
                
                // Add active class to clicked tab
                this.classList.add('active');
                
                // Show corresponding content
                const tabType = this.getAttribute('data-pricing');
                pricingContents.forEach(content => {
                    content.classList.remove('active');
                    if (content.id === tabType + '-pricing') {
                        content.classList.add('active');
                    }
                });
            });
        });
    }
    
    // Testimonial slider functionality
    const testimonialSlides = document.querySelectorAll('.testimonial-slide');
    const testimonialIndicators = document.querySelectorAll('.testimonial-indicators .indicator');
    const prevTestimonialBtn = document.querySelector('.prev-testimonial');
    const nextTestimonialBtn = document.querySelector('.next-testimonial');
    let currentTestimonial = 0;
    
    function showTestimonial(index) {
        // Hide all testimonials
        testimonialSlides.forEach(slide => slide.classList.remove('active'));
        
        // Update indicators
        if (testimonialIndicators.length) {
            testimonialIndicators.forEach(indicator => indicator.classList.remove('active'));
            if (testimonialIndicators[index]) testimonialIndicators[index].classList.add('active');
        }
        
        // Show the current testimonial
        if (testimonialSlides[index]) testimonialSlides[index].classList.add('active');
        currentTestimonial = index;
    }
    
    // Set up testimonial slider controls if they exist
    if (testimonialSlides.length > 1) {
        // Auto testimonial change
        let testimonialInterval = setInterval(() => {
            let nextTestimonial = (currentTestimonial + 1) % testimonialSlides.length;
            showTestimonial(nextTestimonial);
        }, 6000);
        
        // Previous testimonial button
        if (prevTestimonialBtn) {
            prevTestimonialBtn.addEventListener('click', function() {
                clearInterval(testimonialInterval);
                let prevTestimonial = (currentTestimonial - 1 + testimonialSlides.length) % testimonialSlides.length;
                showTestimonial(prevTestimonial);
                
                // Restart auto testimonial
                testimonialInterval = setInterval(() => {
                    let nextTestimonial = (currentTestimonial + 1) % testimonialSlides.length;
                    showTestimonial(nextTestimonial);
                }, 6000);
            });
        }
        
        // Next testimonial button
        if (nextTestimonialBtn) {
            nextTestimonialBtn.addEventListener('click', function() {
                clearInterval(testimonialInterval);
                let nextTestimonial = (currentTestimonial + 1) % testimonialSlides.length;
                showTestimonial(nextTestimonial);
                
                // Restart auto testimonial
                testimonialInterval = setInterval(() => {
                    let nextTestimonial = (currentTestimonial + 1) % testimonialSlides.length;
                    showTestimonial(nextTestimonial);
                }, 6000);
            });
        }
        
        // Indicator buttons
        if (testimonialIndicators.length) {
            testimonialIndicators.forEach((indicator, index) => {
                indicator.addEventListener('click', function() {
                    clearInterval(testimonialInterval);
                    showTestimonial(index);
                    
                    // Restart auto testimonial
                    testimonialInterval = setInterval(() => {
                        let nextTestimonial = (currentTestimonial + 1) % testimonialSlides.length;
                        showTestimonial(nextTestimonial);
                    }, 6000);
                });
            });
        }
    }
    
    // Book Now button functionality
    const bookNowBtn = document.getElementById('book-now');
    if (bookNowBtn) {
        bookNowBtn.addEventListener('click', function() {
            const bookingSection = document.getElementById('book-appointment') || document.getElementById('contact');
            if (bookingSection) {
                window.scrollTo({
                    top: bookingSection.offsetTop - 70,
                    behavior: 'smooth'
                });
                
                // Focus on the first field
                setTimeout(() => {
                    const firstField = bookingSection.querySelector('input[type="text"], input[type="email"], input[type="tel"]');
                    if (firstField) firstField.focus();
                }, 1000);
            }
        });
    }
    
    // Contact form validation and submission
    const contactForm = document.getElementById('contact-form');
    if (contactForm) {
        contactForm.addEventListener('submit', function(e) {
            e.preventDefault();
            
            // Basic validation
            const name = document.getElementById('name').value;
            const email = document.getElementById('email').value;
            const message = document.getElementById('message').value;
            
            if (!name || !email || !message) {
                alert('Please fill in all required fields');
                return;
            }
            
            // Email validation with regex
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!emailRegex.test(email)) {
                alert('Please enter a valid email address');
                return;
            }
            
            // Simulate form submission (in a real app, you'd send data to a server)
            alert('Thank you for your message! We will get back to you soon.');
            contactForm.reset();
        });
    }
    
    // Booking form validation and submission
    const bookingForm = document.getElementById('booking-form');
    if (bookingForm) {
        bookingForm.addEventListener('submit', function(e) {
            e.preventDefault();
            
            // Basic validation
            const name = document.getElementById('booking-name').value;
            const phone = document.getElementById('booking-phone').value;
            const service = document.getElementById('booking-service').value;
            const date = document.getElementById('booking-date').value;
            
            if (!name || !phone || !service || !date) {
                alert('Please fill in all required fields');
                return;
            }
            
            // Phone validation with regex
            const phoneRegex = /^[\d\s\-\(\)\+]+$/;
            if (!phoneRegex.test(phone)) {
                alert('Please enter a valid phone number');
                return;
            }
            
            // Date validation - ensure it's not in the past
            const selectedDate = new Date(date);
            const today = new Date();
            today.setHours(0, 0, 0, 0);
            
            if (selectedDate < today) {
                alert('Please select a future date');
                return;
            }
            
            // Simulate form submission (in a real app, you'd send data to a server)
            alert('Thank you for your booking! We will confirm your appointment shortly.');
            bookingForm.reset();
        });
    }
    
    // Service card hover effect
    const serviceCards = document.querySelectorAll('.service-card');
    serviceCards.forEach(card => {
        card.addEventListener('mouseenter', function() {
            this.classList.add('hovered');
        });
        
        card.addEventListener('mouseleave', function() {
            this.classList.remove('hovered');
        });
    });
    
    // Animate elements when they come into view
    const animateOnScroll = function() {
        const elements = document.querySelectorAll('.fade-in, .slide-in, .zoom-in');
        
        elements.forEach(element => {
            const elementPosition = element.getBoundingClientRect().top;
            const windowHeight = window.innerHeight;
            
            if (elementPosition < windowHeight - 100) {
                element.classList.add('visible');
            }
        });
    };
    
    // Run animation check on scroll
    window.addEventListener('scroll', animateOnScroll);
    // Run once on page load
    animateOnScroll();
    
    // Update copyright year
    const copyrightYear = document.getElementById('copyright-year');
    if (copyrightYear) {
        copyrightYear.textContent = new Date().getFullYear();
    }
    
    // Add animation classes to elements
    document.querySelectorAll('.section-header').forEach(header => {
        header.classList.add('fade-in');
    });
    
    document.querySelectorAll('.service-card, .pricing-card, .feature').forEach((card, index) => {
        card.classList.add('slide-in');
        card.style.animationDelay = (index * 0.1) + 's';
    });
});