<template>
    <div class="w-full bg-card h-12 border-t flex">
        <!-- Start Menu -->
        <div class="flex items-center justify-center gap-2 ml-2 h-full">
            <button
                @click="isStartOpen = !isStartOpen"
                class="h-8 w-8 transition-colors cursor-pointer"
                :class="isStartOpen ? 'bg-primary' : 'bg-foreground'"
                :style="{
                    maskImage: `url(${JavaLogoBlack})`,
                    WebkitMaskImage: `url(${JavaLogoBlack})`,
                    maskSize: 'contain',
                    maskRepeat: 'no-repeat',
                    maskPosition: 'center'
                }"
                aria-label="Java Logo"
            />
            
            <Marker separator orientation="vertical" class="my-2" />
        </div>

        <!-- Apps opened -->
        <div>

        </div>

        <!-- System Tray -->
        <div class="flex ml-auto mr-2 gap-2">
            <Marker separator orientation="vertical" class="my-2" />

            <!-- Time -->
            <div class="flex items-center justify-center flex-col">
                <span class="text-base font-semidbold leading-none">{{ currentTime }}</span>
                <span class="text-sm font-semidbold leading-none"">{{ currentDate }}</span>
            </div>
        </div>
    </div>
</template>

<script lang="ts">
import { defineComponent } from "vue";
import JavaLogoBlack from "../../../assets/JavaLogoBlack.png";

export default defineComponent({
    name: "TaskBar",

    data() {
        return {
            JavaLogoBlack: JavaLogoBlack,
            isStartOpen: false,
        };
    },

    computed: {
        currentTime(): string {
            const now = new Date();
            // Format in 24hr format and hh:mm
            return now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', hour12: false });
        },

        currentDate(): string {
            const now = new Date();
            // Format in dd/mm/yyyy
            return now.toLocaleDateString();
        }
    },

    methods: {
        
    }
});
</script>