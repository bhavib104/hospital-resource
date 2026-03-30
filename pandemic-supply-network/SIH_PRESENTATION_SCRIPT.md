# Complete SIH Master Presentation Script

This script uses the **new interactive UI** so you never have to look at Swagger or code during the presentation. Keep this file open on a second monitor while you present. 

## 🎬 1. Setting the Stage
**What to Do:** Open `http://localhost:8080/index.html` and leave it on the Login screen.
**What to Say:** "During pandemics, a massive problem is **Supply Hoarding**. Large hospitals take everything, while small clinics run out of oxygen and patients die. To fix this, we built a fully functional Backend Platform driven by a **Two-Phase Resource Allocation AI**."

## 🏥 2. Simulating the Crisis (Hospital Demo)
**What to Do:** 
1. Click the **Hospital** tab.
2. Under "Select Hospital Profile", open the dropdown and click **City General Hospital (Urgency Level 5)**.
3. Click **Authenticate & Log In**.
**What to Say:** "Our dashboard pulls live entities directly from our PostgreSQL database. We are now dynamically logged in as *City General Hospital*, which has a critical **Urgency Level of 5**."

**What to Do:** 
1. In the **Request Emergency Supplies** box, select **Oxygen Cylinders**.
2. Type in **300** for the quantity. 
3. Click the blue **Step 1: Broadcast Request** button. (IMPORTANT: You MUST do this step so the AI has something to allocate!).
**What to Say:** "The hospital just broadcasted an emergency request for 300 cylinders to the entire state grid. However, there is a massive statewide shortage."

## 🏭 3. The Supply Chain (Vendor Demo)
**What to Do:** 
1. Click **Log out** at the top right. 
2. Click the **Vendor** tab and click **Log in**.
3. Point to the screen.
**What to Say:** "We are now logged in as *Oxygen Solutions Inc.*, a statewide supplier. They can see the live crisis unfolding, but unfortunately, they only have 100 cylinders available right now to supply the entire city."

## 🧠 4. The Magic: Two-Phase Allocation AI
**What to Do:** 
1. Under "Global Administrative Controls", click the red **🚀 Trigger AI Allocation Engine** button.
**What to Say:** "This is the core of our SIH project. We just triggered the Allocation Engine. Standard systems use First-Come-First-Serve. Our engine uses two distinct phases to solve this:"

> **Phase 1 (The Equity Phase):** "The engine scans the global shortage and immediately hard-allocates a strict **10% survival baseline** to EVERY hospital that requested supplies today. This mathematical baseline guarantees that absolutely no hospital is left with zero oxygen."

> **Phase 2 (The Efficiency Phase):** "With the remaining oxygen, the engine filters every hospital by their **Urgency Level**. It realizes our City General Hospital is Level 5, prioritizing it over standard clinics. It then uses the **Haversine Distance Formula** on GPS coordinates to instantly match that hospital with the absolute closest vendor to minimize transport time."

## 📊 5. The Proof
**What to Do:** 
1. Click the **📋 View Alloc Logs** button. 
2. Scroll to the JSON output at the bottom.
**What to Say:** "As you can see in the traceability logs, the backend instantly solved the shortage mathematically, locking in the exact quantities for the hospitals, and broadcasting real-time Kafka events to the delivery network."

---
*Tips for questions:*
- **"Where is the data stored?"** -> "It is permanently stored in a production PostgreSQL database that our Spring Boot application connects to via Hibernate."
- **"What if the user enters wrong data?"** -> "The backend validates inputs using strict Data Transfer Object (DTO) rules before anything hits the database."
