<template>
    <main class="h-screen relative">
        <Window>
            <Terminal />
        </Window>

        <div class="absolute bottom-0 left-0 right-0">
            <TaskBar />
        </div>
    </main>
</template>

<script lang="ts">
import { defineComponent } from "vue";
import TaskBar from "../components/DE/TaskBar/TaskBar.vue";
import Window from "../components/DE/Window.vue";
import Terminal from "../components/Apps/Terminal.vue";

export default defineComponent({
    name: "IndexPage",

    components: {
        TaskBar,
        Window,
        Terminal
    },

    data() {
        return {

        };
    },

    computed: {
        
    },

    methods: {
        
    }
});
</script>
