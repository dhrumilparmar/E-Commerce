import { stitch } from "@google/stitch-sdk";
import fs from 'fs';

async function main() {
  // STITCH_API_KEY should be set via environment variable (.env)
  if (!process.env.STITCH_API_KEY) {
    console.warn("WARNING: STITCH_API_KEY is not set.");
  }
  
  console.log("Connecting to Stitch project 'Ecommerce website'...");
  let project;
  try {
    project = await stitch.createProject("Ecommerce website");
    console.log("Created project ID:", project.id);
  } catch (e) {
    console.log("Project creation note:", e.message);
    const projects = await stitch.projects();
    project = projects.find(p => p.data?.title?.toLowerCase().includes("ecommerce")) || projects[0];
    console.log("Using project:", project ? project.id : "None found");
  }

  if (!project) {
    throw new Error("No Stitch project found.");
  }

  const designMd = fs.readFileSync("/home/it2206/E-Commerce/ui.md", "utf8");
  const designMdBase64 = Buffer.from(designMd).toString("base64");

  console.log("Uploading design.md...");
  try {
    const uploadedDesign = await project.uploadDesignMd(designMdBase64);
    await project.createDesignSystemFromDesignMd(uploadedDesign, "DESKTOP");
    console.log("Design system created from DESIGN.md successfully.");
  } catch (err) {
    console.log("Design system upload note:", err.message);
  }

  const screensToGenerate = [
    "Login Screen with email, password inputs and submit button, adhering to ui.md design tokens",
    "Register Screen with full name, email, phone number, password, and confirm password fields",
    "Profile Screen showing read-only email and phone number, and editable name field",
    "Change Password Screen with current password, new password, and confirm new password fields"
  ];

  for (const desc of screensToGenerate) {
    console.log(`Generating screen: ${desc}...`);
    const screen = await project.generate(desc, "DESKTOP");
    console.log(`Generated screen ID: ${screen.id}`);
  }

  console.log("All screens successfully generated and registered in Stitch!");
}

main().catch(err => {
  console.error("Error:", err);
  process.exit(1);
});
