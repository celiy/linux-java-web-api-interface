<template>
    <Resizable
        class="min-h-[480px] min-w-[640px] bg-card/50 rounded border shadow-lg flex flex-col overflow-hidden"
        :width="640"
        :height="480"
        :hover-border="false"
        :show-size-overlay="false"
        :max-width="$project.device.viewportWidth"
        :max-height="$project.device.viewportHeight"
        :disabled-edges="['top-right']"
        movable-id="123"
    >
        <div class="bg-card flex justify-between items-center h-5" movable="123">
            <!-- App icon -->
            <span class="fa-solid fa-money"/>

            <!-- Close, minimize , restore/fullscreen -->
            <div class="flex gap-2 text-xs mx-2">
                <button class="fa-solid fa-window-minimize"></button>
                <button class="fa-solid fa-window-maximize"></button>
                <button class="fa-solid fa-xmark"></button>
            </div>
        </div>

        <div>
            <slot />
        </div>
     </Resizable>
</template>