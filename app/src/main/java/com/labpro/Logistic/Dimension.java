package com.labpro.Logistic;

public class Dimension {
        private double length; // in mm
        private double width; // in mm
        private double height; // in mm
        
        public Dimension(double length, double width, double height) {
                if (length <= 0 || width <= 0 || height <= 0) {
                        throw new IllegalArgumentException("Dimensi harus lebih besar dari 0");
                }

                this.length = length;
                this.width = width;
                this.height = height;
        }
        
        public double getLength() {
                return this.length;
        }
        
        public double getWidth() {
                return this.width;
        }
        
        public double getHeight() {
                return this.height;
        }

        public double setLength(double length) {
                if (length <= 0) {
                        throw new IllegalArgumentException("Length must be greater than zero");
                }
                this.length = length;
                return this.length;
        }
        public double setWidth(double width) {
                if (width <= 0) {
                        throw new IllegalArgumentException("Width must be greater than zero");
                }
                this.width = width;
                return this.width;
        }
        public double setHeight(double height) {
                if (height <= 0) {
                        throw new IllegalArgumentException("Height must be greater than zero");
                }
                this.height = height;
                return this.height;
        }

        public double getVolume() {
                return this.length * this.width * this.height; // volume in cubic mm
        }
        
        @Override
        public String toString() {
                return String.format("Dimensions{length=%.2f mm, width=%.2f mm, height=%.2f mm}", this.length, this.width, this.height);
        }
}
